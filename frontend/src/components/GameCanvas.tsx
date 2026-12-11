import { useEffect, useRef } from 'react'
import { GameScene } from '../three/scene'
import { connection } from '../game/connection'
import { gameStore } from '../game/store'
import { gameAudio } from '../game/audio'

export function GameCanvas() {
  const containerRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    const container = containerRef.current
    if (!container) return

    const scene = new GameScene(container, {
      onMove: (x, z) => {
        connection.sendMove(x, z)
        gameStore.setMoveTarget({ x, z })
      },
      onAttack: (name) => {
        const state = gameStore.getState()

        // оружие на перезарядке — выстрела и эффектов нет
        if (gameStore.isCooldownActive()) {
          gameStore.pulseCooldown()
          if (!state.muted) gameAudio.cooldown()
          return false
        }

        // цель вне радиуса поражения — выстрела нет (сервер тоже отклонит)
        const range = state.weapon?.distance
        const target = state.others[name]
        if (range != null && state.me && target) {
          const dx = state.me.position.x - target.position.x
          const dz = state.me.position.z - target.position.z
          if (Math.hypot(dx, dz) > range) {
            gameStore.appendLog(
              `Слишком далеко: "${name}" вне радиуса атаки`,
              'warning',
            )
            if (!state.muted) gameAudio.cooldown()
            return false
          }
        }

        connection.sendAttack(name)
        return true
      },
    })

    const sync = () => {
      const state = gameStore.getState()
      if (state.me) scene.setSelf(state.me)
      scene.setOthers(Object.values(state.others))
      scene.setAttackRange(state.weapon?.distance ?? null)

      // Серверная позиция достигла цели — подсветку маршрута убираем
      if (
        state.moveTarget &&
        state.me &&
        state.me.position.x === state.moveTarget.x &&
        state.me.position.z === state.moveTarget.z
      ) {
        gameStore.setMoveTarget(null)
      }
      scene.setMoveTarget(gameStore.getState().moveTarget)
    }

    sync()
    const unsubscribe = gameStore.subscribe(sync)
    scene.start()

    return () => {
      unsubscribe()
      scene.dispose()
    }
  }, [])

  return <div className="canvas-container" ref={containerRef} />
}
