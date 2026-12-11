package com.ukhanov.greenbox.manager.combat;

import com.ukhanov.greenbox.pool.command.AttackCommand;
import com.ukhanov.greenbox.config.game.GameLogger;
import com.ukhanov.greenbox.exception.GameException;
import com.ukhanov.greenbox.manager.event.PlayerEvent;
import com.ukhanov.greenbox.manager.combat.dto.AttackCost;
import com.ukhanov.greenbox.manager.combat.dto.AttackDistanceInfo;
import com.ukhanov.greenbox.manager.combat.dto.WeaponCooldown;
import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.model.weapon.dto.WeaponGL;
import com.ukhanov.greenbox.pool.CommandPool;
import com.ukhanov.greenbox.pool.PlayerPool;
import com.ukhanov.greenbox.pool.WeaponPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CombatService {
    @Autowired
    private WeaponPool weaponPool;
    @Autowired
    private PlayerEvent playerEvent;
    @Autowired
    private CommandPool<AttackCommand> attackPool;
    @Autowired
    private PlayerPool playerPool;
    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    private final Map<String, Long> acceptAttackTimes = new ConcurrentHashMap<>();

    public void singleAttackInit(String attackerName) {
        // Этап: Проверка существования атакующего
        PlayerGL attacker = playerPool.getPlayer(attackerName)
                .orElseThrow(() -> {
                    return GameException.notFound("Игрок не найден", attackerName);
                });

        // Этап: Получение команд атаки
        Deque<AttackCommand> commands = attackPool.getAllCommands(attackerName);
        if (commands.isEmpty()) {
            return;
        }
        // Этап. Получение оружия
        WeaponGL weaponGL = getAttackerWeapon(attackerName);

        synchronized (acceptAttackTimes) {
            // Этап: Инициализация времени атаки
            if (acceptAttackTimes.get(attackerName) == null) {
                long now = Instant.now().toEpochMilli();
                acceptAttackTimes.put(attackerName, now + weaponGL.getShootSpeed());
                GameLogger.info("singleAttackInit: Инициализирован cooldown для " + attackerName + ", shootSpeed=" + weaponGL.getShootSpeed());
            }

            // Этап: Проверка перезарядки
            long now = Instant.now().toEpochMilli();
            long acceptTime = acceptAttackTimes.get(attackerName);
            boolean ready = now >= acceptTime;
            GameLogger.info("singleAttackInit: Cooldown проверка для " + attackerName + ": now=" + now + ", accept=" + acceptTime + ", ready=" + ready);
            if (ready) {

                // Этап: Сортировка и ограничение команд (не более 4х атак без КД)
                List<AttackCommand> newAttackCommands = commands.stream()
                        .sorted(Comparator.comparing(AttackCommand::getPriority, Comparator.reverseOrder())
                                .thenComparing(AttackCommand::getTime, Comparator.reverseOrder()))
                        .limit(4)
                        .toList();
                GameLogger.info("singleAttackInit: Отобрано " + newAttackCommands.size() + " команд для обработки");

                // Этап: Обработка команд атаки
                for (AttackCommand command : newAttackCommands) {
                    PlayerGL aPlayer = playerPool.getPlayer(attackerName).orElseThrow(() -> {
                        return GameException.notFound("Игрока нет в бассейне, но атака им инициирована", attackerName);
                    });
                    PlayerGL tPlayer = playerPool.getPlayer(command.getTargetNick()).orElseThrow(() -> {
                        return GameException.notFound("Игрока нет в бассейне, но атака им инициирована", command.getTargetNick());
                    });

                    WeaponGL weapon = getAttackerWeapon(attackerName);
                    double distance = aPlayer.getPosition().distanceTo(tPlayer.getPosition());

                    GameLogger.info("singleAttackInit: Проверка дистанции: attacker=" + attackerName + ", target=" + command.getTargetNick() + ", dist=" + distance + ", max=" + weapon.getDistance());

                    // Отказ только если цель ДАЛЬШЕ радиуса (ровно на границе — попадание)
                    if (distance > weapon.getDistance()) {
                        simpMessagingTemplate.convertAndSendToUser(
                                attackerName,
                                "/topic/combat",
                                new AttackDistanceInfo(tPlayer.getName() + " - слишком далеко!"));
                        attackPool.removeCommand(attackerName, command);
                        GameLogger.info("singleAttackInit: Слишком далеко, удалена команда для цели=" + command.getTargetNick());
                        return;
                    }

                    calculatePvpDamage(attackerName, command.getTargetNick(), command);
                    attackPool.removeCommand(attackerName, command);
                }

                // Этап: Обновление времени перезарядки
                long newAccept = now + weaponGL.getShootSpeed();
                acceptAttackTimes.put(attackerName, newAccept);
                GameLogger.info("singleAttackInit: Cooldown обновлён для " + attackerName + ": newAccept=" + newAccept);
            } else {
                // Этап: Игрок на перезарядке OK
                long attackCooldownLeft = acceptAttackTimes.get(attackerName) - now;
                GameLogger.info("singleAttackInit: На cooldown для " + attackerName + ", осталось " + attackCooldownLeft + " мс");
                simpMessagingTemplate.convertAndSendToUser(
                        attackerName,
                       "/topic/combat",
                        new WeaponCooldown(attackerName, attackCooldownLeft, false));
            }
        }
    }

    private void calculatePvpDamage(String attacker, String targetPlayer, AttackCommand command) {
        PlayerGL aPlayer = playerPool.getPlayer(attacker).orElseThrow(() -> {
            return GameException.notFound("Игрока нет в бассейне, но атака им инициирована", attacker);
        });
        PlayerGL tPlayer = playerPool.getPlayer(targetPlayer).orElseThrow(() -> {
            return GameException.notFound("Игрока нет в бассейне, но атака им инициирована", targetPlayer);
        });

        WeaponGL weapon = getAttackerWeapon(attacker);

        // Этап: Проверка здоровья игроков
        if (aPlayer.getHP() <= 0 || tPlayer.getHP() <= 0) {
            attackPool.removeCommand(attacker, command);
            return;
        }

        // Этап: Урон атакующему
        synchronized (aPlayer) {
            Double costOfShoot = weapon.getHpCost();
            aPlayer.setHP(aPlayer.getHP() - costOfShoot);
            if (aPlayer.getHP() <= 0) {
                playerEvent.playerDead(attacker, attacker, command);
                attackPool.removeCommand(attacker, command);
                return;  // Выходим, чтобы не наносить урон цели после смерти атакующего
            }

        }

        // Этап: Урон цели
        synchronized (tPlayer) {
            Double damage = weapon.getDamage();
            tPlayer.setHP(tPlayer.getHP() - damage);

            if (tPlayer.getHP() <= 0) {
                playerEvent.playerDead(targetPlayer, attacker, command);
                playerEvent.playerWin(attacker, targetPlayer);
                attackPool.removeCommand(attacker, command);
                return;  // Выходим после смерти цели
            }

            simpMessagingTemplate.convertAndSendToUser(
                    attacker,
                    "/topic/combat",
                    new AttackCost(attacker, targetPlayer, damage));

            simpMessagingTemplate.convertAndSendToUser(
                    targetPlayer,
                    "/topic/combat",
                    new AttackCost(attacker, targetPlayer, damage));
        }

        // Финальное удаление команды, если никто не умер
        attackPool.removeCommand(attacker, command);
        GameLogger.info("calculatePvpDamage: Команда удалена, никто не умер");
    }

    private WeaponGL getAttackerWeapon(String attacker) {
        return weaponPool.getDefaultWeapon();
    }
}