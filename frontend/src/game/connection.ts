import { Client } from '@stomp/stompjs'
import { gameStore } from './store'
import { formatCombatMessage } from './combatLog'
import type { PlayerGL, PlayerInfo, Position } from '../types'

function normalizePlayer(raw: Record<string, unknown>): PlayerGL {
  const hp = (raw.HP ?? raw.hp ?? 0) as number
  return {
    ...(raw as unknown as PlayerGL),
    HP: hp,
    position: (raw.position as Position) ?? { x: 0, y: 0, z: 0 },
  }
}

export class GameConnection {
  private client: Client | null = null
  private infoTimer: number | null = null

  connect() {
    if (this.client) return

    const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
    const client = new Client({
      brokerURL: `${protocol}://${window.location.host}/ws-game/websocket`,
      reconnectDelay: 3000,
      onConnect: () => {
        gameStore.setWsStatus('connected')

        client.subscribe('/user/topic/info', (msg) => {
          gameStore.setMe(normalizePlayer(JSON.parse(msg.body)))
        })

        client.subscribe('/user/topic/position', (msg) => {
          gameStore.updateOwnPosition(JSON.parse(msg.body) as Position)
        })

        client.subscribe('/user/topic/env', (msg) => {
          const env = JSON.parse(msg.body) as {
            player?: Array<Record<string, unknown>>
          }
          const list: PlayerInfo[] = (env.player ?? []).map((p) => ({
            name: String(p.name),
            HP: (p.HP ?? p.hp ?? 0) as number,
            winCount: (p.winCount ?? 0) as number,
            position: (p.position as Position) ?? { x: 0, y: 0, z: 0 },
          }))
          gameStore.setOthers(list)
        })

        client.subscribe('/user/topic/combat', (msg) => {
          const formatted = formatCombatMessage(JSON.parse(msg.body))
          gameStore.appendLog(formatted.text, formatted.kind)
        })

        this.requestInfo()
        // сервер не пушит info при изменении HP — запрашиваем периодически
        this.infoTimer = window.setInterval(() => this.requestInfo(), 1000)
      },
      onDisconnect: () => {
        this.stopInfoTimer()
        gameStore.setWsStatus('disconnected')
      },
      onStompError: (frame) => {
        console.error('STOMP error:', frame.headers['message'], frame.body)
        this.stopInfoTimer()
        gameStore.setWsStatus('disconnected')
      },
      onWebSocketClose: () => {
        this.stopInfoTimer()
        gameStore.setWsStatus('disconnected')
      },
    })

    this.client = client
    gameStore.setWsStatus('connecting')
    client.activate()
  }

  disconnect() {
    this.stopInfoTimer()
    const client = this.client
    this.client = null
    if (client) void client.deactivate()
    gameStore.setWsStatus('disconnected')
  }

  requestInfo() {
    if (!this.client?.connected) return
    this.client.publish({ destination: '/app/api/v1/player/info', body: '{}' })
  }

  sendMove(x: number, z: number) {
    if (!this.client?.connected) return
    const command = {
      time: new Date().toISOString(),
      priority: 1,
      targetPos: { x, y: 0, z },
    }
    this.client.publish({
      destination: '/app/api/v1/player/move',
      body: JSON.stringify(command),
    })
  }

  sendAttack(targetNick: string) {
    if (!this.client?.connected) return
    const command = {
      time: new Date().toISOString(),
      priority: 1,
      targetNick,
    }
    this.client.publish({
      destination: '/app/api/v1/player/attack',
      body: JSON.stringify(command),
    })
    gameStore.appendLog(`Атака по цели "${targetNick}"`, 'attack')
  }

  private stopInfoTimer() {
    if (this.infoTimer !== null) {
      window.clearInterval(this.infoTimer)
      this.infoTimer = null
    }
  }
}

export const connection = new GameConnection()
