import { useEffect, useState } from 'react'
import { useGameState } from '../game/store'

export function Hud() {
  const { me, wsStatus, cooldownUntil, cooldownPulse } = useGameState()
  const [cooldownLeft, setCooldownLeft] = useState(0)

  useEffect(() => {
    const tick = () =>
      setCooldownLeft(Math.max(0, cooldownUntil - Date.now()))
    tick()
    const id = window.setInterval(tick, 100)
    return () => window.clearInterval(id)
  }, [cooldownUntil])

  return (
    <div className="hud">
      <div>
        <b id="player-name">{me?.name ?? 'Загрузка…'}</b>
        {wsStatus !== 'connected' && (
          <span className="ws-status"> ({wsStatus === 'connecting' ? 'подключение…' : 'нет связи'})</span>
        )}
      </div>
      <div>❤️ {me ? Math.max(0, Math.ceil(me.HP)) : '—'}</div>
      <div>
        ⚔️ {me?.baseDamage ?? '—'} | 🏃 {me?.speed ?? '—'}
      </div>
      <div>💰 {me?.balance ?? '—'}</div>
      <div>
        🏆 {me?.winCount ?? 0} / 💀 {me?.deathCount ?? 0}
      </div>
      {cooldownLeft > 0 && (
        <div className="cooldown-indicator" key={cooldownPulse}>
          🔁 Перезарядка {(cooldownLeft / 1000).toFixed(1)} с
        </div>
      )}
    </div>
  )
}
