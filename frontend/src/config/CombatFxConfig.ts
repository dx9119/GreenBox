/** Параметры боевых визуальных эффектов (лазер, вспышка, отдача). */
export class CombatFxConfig {
  /** Цвет луча лазера. */
  static readonly LASER_COLOR = 0x66ffcc
  /** Длительность луча, сек. */
  static readonly LASER_DURATION_S = 0.18
  /** Радиус луча, юнитов. */
  static readonly LASER_RADIUS = 0.05
  /** Длительность вспышки у ствола, сек. */
  static readonly FLASH_DURATION_S = 0.1
  /** Радиус вспышки у ствола, юнитов. */
  static readonly FLASH_RADIUS = 0.2
  /** Высота точки выстрела/попадания относительно ног, юнитов. */
  static readonly SHOT_HEIGHT = 1.3
  /** Длительность анимации атаки (отдача), сек. */
  static readonly ATTACK_ANIM_S = 0.25
  /** Максимальный угол наклона тела при отдаче, радиан. */
  static readonly RECOIL_ANGLE = 0.4
}
