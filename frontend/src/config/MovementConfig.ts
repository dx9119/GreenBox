/**
 * Параметры движения клиента.
 * Значения и формулы должны совпадать с бекендом:
 * backend/src/main/java/com/ukhanov/greenbox/config/game/GameTimingConfig.java
 *
 * Скорость движения вычисляется из характеристики speed игрока
 * (мс между серверными шагами) — новые характеристики, влияющие на
 * скорость, должны добавляться здесь, а не размазываться по коду.
 */
export class MovementConfig {
  /** Период игрового цикла бекенда, мс. */
  static readonly TICK_MS = 200
  /** Размер серверного шага, юнитов. */
  static readonly STEP_UNITS = 1
  /** Скорость по умолчанию, мс между шагами (зеркало Player.speed по умолчанию). */
  static readonly DEFAULT_SPEED = 500
  /** Дальность, при превышении которой цель телепортируется ( Респаун, резкий скачок). */
  static readonly TELEPORT_DISTANCE = 5

  /**
   * Эффективный интервал серверных шагов для характеристики speed, мс.
   * Шаги выполняются на тиках игрового цикла, поэтому округляем вверх
   * до кратного TICK_MS (как GameTimingConfig.stepIntervalMs на бекенде).
   */
  static stepIntervalMs(speed: number): number {
    const normalized = Math.max(0, speed)
    const ticks = Math.max(1, Math.ceil(normalized / this.TICK_MS))
    return ticks * this.TICK_MS
  }

  /** Постоянная скорость вдоль одной оси, юнитов в секунду. */
  static unitsPerSecond(speed: number): number {
    return (this.STEP_UNITS * 1000) / this.stepIntervalMs(speed)
  }
}
