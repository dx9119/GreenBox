import { useSyncExternalStore } from 'react'
import type { PlayerGL, PlayerInfo, Position } from '../types'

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
  log: LogEntry[]
  wsStatus: WsStatus
  muted: boolean
  damageFlash: number
}

let state: GameState = {
  me: null,
  others: {},
  log: [],
  wsStatus: 'disconnected',
  muted: false,
  damageFlash: 0,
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

  reset() {
    set({
      me: null,
      others: {},
      log: [],
      wsStatus: 'disconnected',
      damageFlash: 0,
    })
  },
}

export function useGameState(): GameState {
  return useSyncExternalStore(gameStore.subscribe, gameStore.getState)
}
