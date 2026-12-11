package com.ukhanov.greenbox.config.game;

/**
 * Параметры лечения победителя в PvP.
 * Победитель получает не более {@link #WINNER_HEAL_SHARE} от maxHP
 * проигравшего, частями в течение {@link #REGEN_DURATION_MS}.
 * Значения должны совпадать с клиентским аналогом (если появится):
 * frontend/src/config/HealConfig.ts
 */
public final class HealConfig {

    private HealConfig() {
    }

    /** Длительность лечения, мс (1 минута). */
    public static final long REGEN_DURATION_MS = 60_000;

    /** Доля от maxHP проигравшего, которую получает победитель. */
    public static final double WINNER_HEAL_SHARE = 0.25;

    /**
     * Количество игровых тиков лечения.
     * «Примерно» по тикам: длительность / период игрового цикла.
     */
    public static long regenTicks() {
        return Math.max(1, REGEN_DURATION_MS / GameTimingConfig.GAME_TICK_MS);
    }

    /**
     * Сумма лечения победителя за одну победу.
     *
     * @param loserMaxHp maxHP проигравшего
     */
    public static double totalHeal(double loserMaxHp) {
        return Math.max(0, loserMaxHp) * WINNER_HEAL_SHARE;
    }

    /** Лечение за один игровой тик (равномерно по всем тикам). */
    public static double healPerTick(double totalHeal) {
        return totalHeal / regenTicks();
    }
}
