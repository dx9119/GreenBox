import { Client } from '@stomp/stompjs'
import { gameStore } from './store'
import { formatCombatMessage } from './combatLog'
import { gameAudio } from './audio'
import { backendConfig } from '../config/BackendConfig'
import type { PlayerGL, PlayerInfo, Position, WeaponInfo } from '../types'

function normalizePlayer(raw: Record<string, unknown>): PlayerGL {
  const hp = (raw.HP ?? raw.hp ?? 0) as number
  return {
    ...(raw as unknown as PlayerGL),
    HP: hp,
    speed: raw.speed as number,
    position: (raw.position as Position) ?? { x: 0, y: 0, z: 0 },
  }
}

export class GameConnection {
  private client: Client | null = null
  private infoTimer: number | null = null

  connect() {
    if (this.client) return

    const client = new Client({
      brokerURL: backendConfig.wsUrl,
      reconnectDelay: 3000,
      onConnect: () => {
        gameStore.setWsStatus('connected')

        client.subscribe('/user/topic/info', (msg) => {
          // личная информация: персонаж + характеристики его оружия
          const data = JSON.parse(msg.body) as {
            player?: Record<string, unknown>
            weapon?: WeaponInfo
          }
          gameStore.setMe(normalizePlayer(data.player ?? (data as Record<string, unknown>)))
          gameStore.setWeapon(data.weapon ?? null)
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
            speed: p.speed as number,
            position: (p.position as Position) ?? { x: 0, y: 0, z: 0 },
          }))
          gameStore.setOthers(list)
        })

        client.subscribe('/user/topic/combat', (msg) => {
          const data = JSON.parse(msg.body) as Record<string, unknown>
          // сообщение о перезарядке оружия (ready=false) запускает локальный кулдаун
          if ('timeToLeft' in data && 'ready' in data) {
            gameStore.setCooldown(
              data.ready === false ? Number(data.timeToLeft ?? 0) : 0,
            )
          }
          const formatted = formatCombatMessage(data)
          gameStore.appendLog(formatted.text, formatted.kind)
          this.playFeedback(data)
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
    if (!gameStore.getState().muted) gameAudio.attack()
  }

  private playFeedback(msg: Record<string, unknown>) {
    const state = gameStore.getState()
    const myName = state.me?.name
    const isCost = 'cost' in msg && 'from' in msg && 'to' in msg

    if (isCost) {
      if (msg.to === myName) {
        gameStore.flashDamage()
        if (!state.muted) gameAudio.hit()
      } else if (msg.from === myName && !state.muted) {
        gameAudio.attack()
      }
      return
    }

    // После поражения респаун — цель маршрута неактуальна (до muted-ветки)
    if ('winner' in msg && 'losser' in msg && msg.losser === myName) {
      gameStore.setMoveTarget(null)
    }

    if (state.muted) return

    if ('ready' in msg && msg.ready === true) {
      gameAudio.ready()
      return
    }

    if ('winner' in msg && 'losser' in msg) {
      if (msg.losser === myName) gameAudio.death()
      else if (msg.winner === myName) gameAudio.win()
      return
    }

    if ('message' in msg && !('from' in msg)) {
      // KamikazeResult
      gameAudio.death()
    }
  }

  private stopInfoTimer() {
    if (this.infoTimer !== null) {
      window.clearInterval(this.infoTimer)
      this.infoTimer = null
    }
  }
}

export const connection = new GameConnection()
