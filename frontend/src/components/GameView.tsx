import { useEffect } from 'react'
import { connection } from '../game/connection'
import { gameStore, useGameState } from '../game/store'
import { gameAudio } from '../game/audio'
import { logout } from '../api/auth'
import { GameCanvas } from './GameCanvas'
import { Hud } from './Hud'
import { CombatLog } from './CombatLog'

interface Props {
  onLoggedOut: () => void
}

export function GameView({ onLoggedOut }: Props) {
  const { muted, damageFlash } = useGameState()

  useEffect(() => {
    connection.connect()
    const unlock = () => gameAudio.unlock()
    window.addEventListener('pointerdown', unlock)
    return () => {
      window.removeEventListener('pointerdown', unlock)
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
      <button
        className="sound-button"
        onClick={() => gameStore.toggleMuted()}
        title={muted ? 'Включить звук' : 'Выключить звук'}
      >
        {muted ? '🔇' : '🔊'}
      </button>
      <button className="logout-button" onClick={handleLogout}>
        Выход
      </button>
      {damageFlash > 0 && (
        <div key={damageFlash} className="damage-flash active" />
      )}
    </div>
  )
}
