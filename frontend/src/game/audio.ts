/**
 * Звуки игры на WebAudio — без внешних аудиофайлов.
 * AudioContext создаётся лениво и разблокируется первым жестом пользователя
 * (gameAudio.unlock() вызывается по pointerdown).
 */
class GameAudio {
  private ctx: AudioContext | null = null

  unlock() {
    const ctx = this.ensure()
    if (ctx.state === 'suspended') void ctx.resume()
  }

  attack() {
    this.tone(520, 0.08, 'square', 0.05)
  }

  hit() {
    this.tone(160, 0.18, 'sawtooth', 0.08)
  }

  ready() {
    this.tone(660, 0.06, 'sine', 0.05)
    this.tone(880, 0.06, 'sine', 0.05, 0.08)
  }

  /** Попытка выстрела во время перезарядки. */
  cooldown() {
    this.tone(180, 0.12, 'square', 0.04)
  }

  win() {
    ;[523, 659, 784].forEach((f, i) => this.tone(f, 0.12, 'sine', 0.06, i * 0.12))
  }

  death() {
    this.tone(220, 0.4, 'sawtooth', 0.07)
    this.tone(110, 0.5, 'sawtooth', 0.07, 0.15)
  }

  private ensure(): AudioContext {
    if (!this.ctx) this.ctx = new AudioContext()
    return this.ctx
  }

  private tone(
    freq: number,
    duration: number,
    type: OscillatorType = 'square',
    volume = 0.05,
    delay = 0,
  ) {
    const ctx = this.ensure()
    if (ctx.state === 'suspended') return
    const start = ctx.currentTime + delay
    const osc = ctx.createOscillator()
    const gain = ctx.createGain()
    osc.type = type
    osc.frequency.setValueAtTime(freq, start)
    gain.gain.setValueAtTime(volume, start)
    gain.gain.exponentialRampToValueAtTime(0.001, start + duration)
    osc.connect(gain).connect(ctx.destination)
    osc.start(start)
    osc.stop(start + duration)
  }
}

export const gameAudio = new GameAudio()
