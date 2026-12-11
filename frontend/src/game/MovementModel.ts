import { MovementConfig } from '../config/MovementConfig'

export interface Vec3 {
  x: number
  y: number
  z: number
}

/**
 * Равномерное (неэкспоненциальное) движение сущности к целевой позиции.
 *
 * - характеристика speed приходит только от бекенда (info/env); без неё
 *   сущность не движется — клиент не подставляет свои значения;
 * - скорость постоянная, разные игроки двигаются со своей скоростью;
 * - движение по осям независимо — так же, как серверный шаг
 *   (по 1 юниту на ось за интервал, диагональ быстрее по двум осям сразу);
 * - первый вызов setTarget и скачок дальше TELEPORT_DISTANCE — телепорт.
 */
export class MovementModel {
  readonly position: Vec3 = { x: 0, y: 0, z: 0 }

  private readonly target: Vec3 = { x: 0, y: 0, z: 0 }
  /** Юнитов в секунду; null — характеристика ещё не получена от бекенда. */
  private ratePerSec: number | null = null
  private hasTarget = false

  get initialized(): boolean {
    return this.hasTarget
  }

  /** Задать скорость из характеристики, присланной бекендом. */
  setSpeed(speed: number | null | undefined): void {
    if (!Number.isFinite(speed)) return
    this.ratePerSec = MovementConfig.unitsPerSecond(speed as number)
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
    if (!this.hasTarget || this.ratePerSec === null || dt <= 0) {
      return this.position
    }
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
