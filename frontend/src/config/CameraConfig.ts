/** Параметры игровой камеры. Все числа — здесь, а не в scene.ts. */
export class CameraConfig {
  /** Смещение камеры относительно персонажа. */
  static readonly OFFSET_X = 0
  static readonly OFFSET_Y = 14
  static readonly OFFSET_Z = 14

  /** Высота точки, в которую смотрит камера. */
  static readonly LOOK_AT_HEIGHT = 1

  /**
   * Коэффициент сглаживания, 1/сек.
   * Используется time-based (1 - exp(-k * dt)) — не зависит от FPS.
   */
  static readonly SMOOTHING = 6

  /** Доля остаточного расстояния, которую проходит камера за dt секунд. */
  static alpha(dt: number): number {
    if (dt <= 0) return 0
    return 1 - Math.exp(-this.SMOOTHING * dt)
  }
}
