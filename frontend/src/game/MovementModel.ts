import { MovementConfig } from '../config/MovementConfig'

export interface Vec3 {
  x: number
  y: number
  z: number
}

/**
 * Равномерное (неэкспоненциальное) движение сущности к целевой позиции.
 *
 * - скорость постоянная и вычисляется из характеристики speed игрока
 *   (см. MovementConfig) — разные игроки могут двигаться с разной скоростью;
 * - движение по осям независимо — так же, как серверный шаг
 *   (по 1 юниту на ось за интервал, диагональ быстрее по двум осям сразу);
 * - первый вызов setTarget и скачок дальше TELEPORT_DISTANCE — телепорт.
 */
export class MovementModel {
  readonly position: Vec3 = { x: 0, y: 0, z: 0 }

  private readonly target: Vec3 = { x: 0, y: 0, z: 0 }
  private ratePerSec: number = MovementConfig.unitsPerSecond(
    MovementConfig.DEFAULT_SPEED,
  )
  private hasTarget = false

  get initialized(): boolean {
    return this.hasTarget
  }

  /** Обновить скорость из характеристики speed игрока. */
  setSpeed(speed: number | null | undefined): void {
    this.ratePerSec = MovementConfig.unitsPerSecond(
      speed ?? MovementConfig.DEFAULT_SPEED,
    )
  }

  setTarget(x: number, y: number, z: number): void {
    if (!this.hasTarget) {
      this.teleport(x, y, z)
      this.hasTarget = true
      return
    }
    if (this.distanceTo(x, z) > MovementConfig.TELEPORT_DISTANCE) {
      this.teleport(x, y, z)
      return
    }
    this.target.x = x
    this.target.y = y
    this.target.z = z
  }

  /** Шаг за dt секунд. Возвращает текущую позицию. */
  update(dt: number): Readonly<Vec3> {
    if (!this.hasTarget || dt <= 0) return this.position
    const maxStep = this.ratePerSec * dt
    this.position.x = axis(this.position.x, this.target.x, maxStep)
    this.position.z = axis(this.position.z, this.target.z, maxStep)
    this.position.y = this.target.y
    return this.position
  }

  private teleport(x: number, y: number, z: number): void {
    this.position.x = x
    this.position.y = y
    this.position.z = z
    this.target.x = x
    this.target.y = y
    this.target.z = z
  }

  private distanceTo(x: number, z: number): number {
    return Math.hypot(x - this.position.x, z - this.position.z)
  }
}

function axis(current: number, target: number, maxStep: number): number {
  const delta = target - current
  if (Math.abs(delta) <= maxStep) return target
  return current + Math.sign(delta) * maxStep
}
