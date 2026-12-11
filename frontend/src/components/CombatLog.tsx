import { useState } from 'react'
import { useGameState } from '../game/store'

export function CombatLog() {
  const { log } = useGameState()
  const [open, setOpen] = useState(false)

  return (
    <>
      <button
        id="combat-icon"
        className="combat-icon"
        onClick={() => setOpen((v) => !v)}
        title="Лог PvP"
      >
        ⚔️
      </button>
      {open && (
        <div id="combat-log" className="combat-log">
          {log.length === 0 && <div className="log-msg">Пока пусто</div>}
          {log.map((entry) => (
            <div key={entry.id} className={`log-msg ${entry.kind}`}>
              <span className="log-time">{entry.time}</span> {entry.text}
            </div>
          ))}
        </div>
      )}
    </>
  )
}
