import { useSyncExternalStore } from 'react'
import type { PlayerGL, PlayerInfo, Position, WeaponInfo } from '../types'

export type LogKind = 'info' | 'success' | 'error' | 'warning' | 'attack' | 'result'

export interface LogEntry {
  id: number
  text: string
  kind: LogKind
  time: string
}

export type WsStatus = 'disconnected' | 'connecting' | 'connected'

export interface GameState {
  me: PlayerGL | null
  others: Record<string, PlayerInfo>
  /** Оружие персонажа (личная характеристика, от бекенда). */
  weapon: WeaponInfo | null
  log: LogEntry[]
  wsStatus: WsStatus
  muted: boolean
  damageFlash: number
  /** Эпоха (ms), до которой оружие на перезарядке; 0 — готово. */
  cooldownUntil: number
  /** Счётчик попыток атаки в кулдауне — для перезапуска CSS-анимации. */
  cooldownPulse: number
  /** Цель последней команды перемещения (для подсветки маршрута). */
  moveTarget: { x: number; z: number } | null
}

let state: GameState = {
  me: null,
  others: {},
  weapon: null,
  log: [],
  wsStatus: 'disconnected',
  muted: false,
  damageFlash: 0,
  cooldownUntil: 0,
  cooldownPulse: 0,
  moveTarget: null,
}

const listeners = new Set<() => void>()
let nextLogId = 0

function set(patch: Partial<GameState>) {
  state = { ...state, ...patch }
  listeners.forEach((l) => l())
}

export const gameStore = {
  getState(): GameState {
    return state
  },

  subscribe(listener: () => void): () => void {
    listeners.add(listener)
    return () => {
      listeners.delete(listener)
    }
  },

  setMe(me: PlayerGL | null) {
    set({ me })
  },

  setOthers(list: PlayerInfo[]) {
    const others: Record<string, PlayerInfo> = {}
    for (const p of list) others[p.name] = p
    set({ others })
  },

  setWeapon(weapon: WeaponInfo | null) {
    set({ weapon })
  },

  updateOwnPosition(pos: Position) {
    if (!state.me) return
    set({ me: { ...state.me, position: pos } })
  },

  setWsStatus(status: WsStatus) {
    set({ wsStatus: status })
  },

  appendLog(text: string, kind: LogKind = 'info') {
    const entry: LogEntry = {
      id: nextLogId++,
      text,
      kind,
      time: new Date().toLocaleTimeString(),
    }
    set({ log: [...state.log.slice(-99), entry] })
  },

  toggleMuted() {
    set({ muted: !state.muted })
  },

  flashDamage() {
    set({ damageFlash: state.damageFlash + 1 })
  },

  /** Оружие на перезарядке ещё ms миллисекунд (0 — снять кулдаун). */
  setCooldown(ms: number) {
    set({ cooldownUntil: ms > 0 ? Date.now() + ms : 0 })
  },

  /** Попытка атаки во время кулдауна — пульс эффекта. */
  pulseCooldown() {
    set({ cooldownPulse: state.cooldownPulse + 1 })
  },

  setMoveTarget(target: { x: number; z: number } | null) {
    set({ moveTarget: target })
  },

  isCooldownActive(): boolean {
    return Date.now() < state.cooldownUntil
  },

  reset() {
    set({
      me: null,
      others: {},
      weapon: null,
      log: [],
      wsStatus: 'disconnected',
      damageFlash: 0,
      cooldownUntil: 0,
      cooldownPulse: 0,
      moveTarget: null,
    })
  },
}

export function useGameState(): GameState {
  return useSyncExternalStore(gameStore.subscribe, gameStore.getState)
}
