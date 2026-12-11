import { useGameState } from '../game/store'

export function Hud() {
  const { me, wsStatus } = useGameState()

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
    </div>
  )
}
