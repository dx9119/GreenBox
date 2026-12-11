package com.ukhanov.greenbox.manager.event;

import com.ukhanov.greenbox.pool.command.AttackCommand;
import com.ukhanov.greenbox.config.game.GameLogger;
import com.ukhanov.greenbox.config.game.HealConfig;
import com.ukhanov.greenbox.exception.GameException;
import com.ukhanov.greenbox.manager.combat.dto.KamikazeResult;
import com.ukhanov.greenbox.manager.heal.HealService;
import com.ukhanov.greenbox.model.player.dto.CharacterInfo;
import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.model.position.Position;
import com.ukhanov.greenbox.pool.CommandPool;
import com.ukhanov.greenbox.pool.PlayerPool;
import com.ukhanov.greenbox.pool.WeaponPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class PlayerEvent {
    @Autowired
    private PlayerPool playerPool;
    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;
    @Autowired
    private CommandPool<AttackCommand> attackPool;
    @Autowired
    private HealService healService;
    @Autowired
    private WeaponPool weaponPool;

    public void playerDead(String looser, String winner, AttackCommand command) {

        try {
            attackPool.removeCommand(winner, command);
            // Этап: Получение проигравшего игрока
            PlayerGL looserGL = playerPool.getPlayer(looser).orElseThrow(() -> {
                return GameException.notFound("Игрока нет в бассейне, но он уничтожен", looser);
            });

            PlayerGL winnerGL = playerPool.getPlayer(winner).orElseThrow(() -> {
                return GameException.notFound("Игрока нет в бассейне, но он уничтожен", winner);
            });

            synchronized (looserGL) {
                Long deathLong = looserGL.getDeathCount();
                looserGL.setDeathCount((deathLong != null ? deathLong + 1 : 1L));
                // Этап: Обновление состояния проигравшего
                looserGL.setPosition(new Position(2, 0, 0));
                looserGL.setHP(10.0);

                // Отправка обновленного состояния (личный топик: персонаж + оружие)
                simpMessagingTemplate.convertAndSendToUser(
                        looserGL.getName(),
                        "/topic/info",
                        new CharacterInfo(looserGL, weaponPool.getDefaultWeaponInfo()));
                GameLogger.info("playerDead: Отправлено info обновление looser=" + looserGL.getName());

                // Этап: Проверка на самоуничтожение
                if (winnerGL.getName().equalsIgnoreCase(looserGL.getName())) {
                    simpMessagingTemplate.convertAndSendToUser(
                            looserGL.getName(),
                            "/topic/combat",
                            new KamikazeResult("Вы самоуничтожились из-за перерасхода HP"));
                    GameLogger.info("playerDead: Самоуничтожение для " + looserGL.getName());
                }

                // Этап: Отправка результата PvP
                simpMessagingTemplate.convertAndSendToUser(
                        looserGL.getName(),
                        "/topic/combat",
                        new PlayerPvpResult(winner, looser, "Проиграл в PvP"));
                GameLogger.info("playerDead: Отправлен PvP-результат looser=" + looserGL.getName());
            }
            GameLogger.info("playerDead: synchronized block завершён");
        } catch (Exception e) {
            GameLogger.error("playerDead: Exception: " + e.getMessage() + ", stack: " + e.toString());
            e.printStackTrace();
        }
    }

    public void playerWin(String winner, String looser) {
        GameLogger.info("playerWin вызван: winner=" + winner + ", looser=" + looser);
        try {
            // Этап: Получение победителя и проигравшего
            PlayerGL looserGL = playerPool.getPlayer(looser).orElseThrow(() -> {
                GameLogger.error("playerWin: looser not found: " + looser);
                return GameException.notFound("Игрока нет в бассейне, но он уничтожен", looser);
            });

            PlayerGL winnerGL = playerPool.getPlayer(winner).orElseThrow(() -> {
                GameLogger.error("playerWin: winner not found: " + winner);
                return GameException.notFound("Игрока нет в бассейне, но он уничтожен", winner);
            });

            synchronized (winnerGL) {
                Long winLong = winnerGL.getWinCount();
                winnerGL.setWinCount((winLong != null ? winLong + 1 : 1L));
                // Этап: лечение победителя — не более 25% от maxHP проигравшего,
                // частями по игровым тикам в течение минуты (HealService)
                Double loserMaxHp = looserGL.getMaxHP();
                double totalHeal = HealConfig.totalHeal(loserMaxHp != null ? loserMaxHp : 0);
                healService.startHeal(winnerGL.getName(), totalHeal);
                // Этап: Отправка результата PvP
                simpMessagingTemplate.convertAndSendToUser(
                        winnerGL.getName(),
                        "/topic/combat",
                        new PlayerPvpResult(winner, looser, "Выйграл в PvP"));
                GameLogger.info("playerWin: Отправлен PvP-результат winner=" + winnerGL.getName());
            }

            GameLogger.info("playerWin: synchronized block завершён");
        } catch (Exception e) {
            GameLogger.error("playerWin: Exception: " + e.getMessage() + ", stack: " + e.toString());
            e.printStackTrace();
        }
    }
}