import { useEffect } from 'react'
import { connection } from '../game/connection'
import { gameStore } from '../game/store'
import { logout } from '../api/auth'
import { GameCanvas } from './GameCanvas'
import { Hud } from './Hud'
import { CombatLog } from './CombatLog'

interface Props {
  onLoggedOut: () => void
}

export function GameView({ onLoggedOut }: Props) {
  useEffect(() => {
    connection.connect()
    return () => {
      connection.disconnect()
      gameStore.reset()
    }
  }, [])

  async function handleLogout() {
    await logout()
    onLoggedOut()
  }

  return (
    <div className="game-root">
      <GameCanvas />
      <Hud />
      <CombatLog />
      <button className="logout-button" onClick={handleLogout}>
        Выход
      </button>
    </div>
  )
}
