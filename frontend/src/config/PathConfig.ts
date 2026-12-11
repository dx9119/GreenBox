/** Параметры подсветки маршрута движения (наложение цвета на клетки). */
export class PathConfig {
  /** Размер подсвеченной клетки, юнитов (чуть меньше 1 — видны границы). */
  static readonly TILE_SIZE = 0.92
  /** Высота подсветки над землёй (над сеткой 0.01). */
  static readonly TILE_Y = 0.015

  /** Нейтральный цвет промежуточных клеток маршрута. */
  static readonly NEUTRAL_COLOR = 0x38bdf8
  /** Цвет клетки назначения (самая яркая). */
  static readonly TARGET_COLOR = 0xfde047

  /** Прозрачность промежуточных клеток: от ближних (нейтральнее) к дальним. */
  static readonly NEUTRAL_OPACITY_MIN = 0.15
  static readonly NEUTRAL_OPACITY_MAX = 0.4
  /** Прозрачность клетки назначения. */
  static readonly TARGET_OPACITY = 0.85

  /** Максимум подсвеченных клеток (весь мир — 120×120). */
  static readonly MAX_CELLS = 300

  /** Прозрачность промежуточной клетки по позиции в маршруте (0..1 к цели). */
  static neutralOpacity(t: number): number {
    const k = Math.max(0, Math.min(1, t))
    return (
      this.NEUTRAL_OPACITY_MIN +
      (this.NEUTRAL_OPACITY_MAX - this.NEUTRAL_OPACITY_MIN) * k
    )
  }
}
