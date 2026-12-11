package com.ukhanov.greenbox.config.game;

/**
 * Тайминги игрового цикла и движения.
 * Значения и формулы должны совпадать с клиентским аналогом:
 * frontend/src/config/MovementConfig.ts
 */
public final class GameTimingConfig {

    private GameTimingConfig() {
    }

    /** Период игрового цикла, мс. */
    public static final long GAME_TICK_MS = 200;

    /** Период сохранения состояния игроков в БД, мс. */
    public static final long SAVE_INTERVAL_MS = 1500;

    /** Размер одного шага движения, юнитов. */
    public static final int MOVE_STEP = 1;

    /**
     * Эффективный интервал между шагами для характеристики speed игрока, мс.
     * Шаги выполняются только на тиках игрового цикла, поэтому интервал
     * округляется вверх до кратного {@link #GAME_TICK_MS}.
     *
     * @param speedMs характеристика speed игрока (мс между шагами)
     */
    public static long stepIntervalMs(long speedMs) {
        long normalized = Math.max(speedMs, 0);
        long ticks = Math.max(1, (normalized + GAME_TICK_MS - 1) / GAME_TICK_MS);
        return ticks * GAME_TICK_MS;
    }
}
