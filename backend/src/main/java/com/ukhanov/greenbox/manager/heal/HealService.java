package com.ukhanov.greenbox.manager.heal;

import com.ukhanov.greenbox.config.game.GameLogger;
import com.ukhanov.greenbox.config.game.HealConfig;
import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.pool.PlayerPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Постепенное лечение победителя в PvP.
 * Победитель получает не более {@link HealConfig#WINNER_HEAL_SHARE} от maxHP
 * проигравшего, равномерными порциями в течение {@link HealConfig#REGEN_DURATION_MS}
 * — частями по игровым тикам ({@link HealConfig#regenTicks()}).
 * Повторная победа сбрасывает текущее лечение и начинает новое.
 */
@Service
public class HealService {

    @Autowired
    private PlayerPool playerPool;

    private static final class Regen {
        double remaining;
        int ticksLeft;

        Regen(double total) {
            this.remaining = total;
            this.ticksLeft = (int) HealConfig.regenTicks();
        }
    }

    private final Map<String, Regen> regens = new ConcurrentHashMap<>();

    /**
     * Начать лечение победителя. Новая победа заменяет текущее лечение.
     *
     * @param winnerName ник победителя
     * @param totalHeal  суммарное лечение (HealConfig.totalHeal от maxHP лузера)
     */
    public void startHeal(String winnerName, double totalHeal) {
        if (!(totalHeal > 0)) {
            regens.remove(winnerName);
            return;
        }
        regens.put(winnerName, new Regen(totalHeal));
        GameLogger.info("startHeal: " + winnerName + " получит " + totalHeal
                + " HP за " + HealConfig.regenTicks() + " тиков");
    }

    /** Применить порцию лечения. Вызывается один раз за игровой тик (GameLoop). */
    public void applyTick() {
        if (regens.isEmpty()) {
            return;
        }
        for (String name : regens.keySet()) {
            Regen regen = regens.get(name);
            if (regen == null) {
                continue;
            }
            PlayerGL player = playerPool.getPlayer(name).orElse(null);
            if (player == null) {
                regens.remove(name);
                continue;
            }
            synchronized (player) {
                Double hp = player.getHP();
                if (hp == null || hp <= 0) {
                    regens.remove(name);
                    continue;
                }
                Double maxHp = player.getMaxHP();
                double cap = maxHp != null ? maxHp : hp;
                if (hp >= cap) {
                    regens.remove(name);
                    continue;
                }
                double chunk = regen.remaining / regen.ticksLeft;
                player.setHP(Math.min(hp + chunk, cap));
                regen.remaining -= chunk;
                regen.ticksLeft--;
                if (regen.ticksLeft <= 0) {
                    regens.remove(name);
                    GameLogger.info("startHeal: лечение " + name + " завершено, HP=" + player.getHP());
                }
            }
        }
    }
}
