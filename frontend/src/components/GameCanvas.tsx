import { useEffect, useRef } from 'react'
import { GameScene } from '../three/scene'
import { connection } from '../game/connection'
import { gameStore } from '../game/store'

export function GameCanvas() {
  const containerRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    const container = containerRef.current
    if (!container) return

    const scene = new GameScene(container, {
      onMove: (x, z) => connection.sendMove(x, z),
      onAttack: (name) => connection.sendAttack(name),
    })

    const sync = () => {
      const state = gameStore.getState()
      if (state.me) scene.setSelf(state.me.position)
      scene.setOthers(Object.values(state.others))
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
