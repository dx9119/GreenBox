import type { LogKind } from './store'

export interface FormattedMessage {
  text: string
  kind: LogKind
}

const REVOKE_MESSAGES: Record<string, string> = {
  QUEUE_LIMIT: 'очередь атаки переполнена',
  NULL_TARGET_PLAYER: 'цель не найдена',
  TARGET_PLAYER_IS_DEAD: 'цель мертва',
  SELF_HARM: 'атака на себя запрещена',
  NOT_ENOUGH_HP: 'недостаточно HP',
}

export function formatCombatMessage(msg: unknown): FormattedMessage {
  if (!msg || typeof msg !== 'object') {
    return { text: 'Пустое сообщение боя', kind: 'warning' }
  }
  const m = msg as Record<string, unknown>

  if ('distanceProblem' in m) {
    return { text: `Слишком далеко: ${m.distanceProblem}`, kind: 'warning' }
  }

  if ('from' in m && 'to' in m && 'revokeStatus' in m) {
    const reason =
      REVOKE_MESSAGES[String(m.revokeStatus)] ?? String(m.revokeStatus)
    return {
      text: `Атака отклонена (${m.from} → ${m.to}): ${reason}`,
      kind: 'error',
    }
  }

  if ('from' in m && 'timeToLeft' in m && 'ready' in m) {
    return m.ready
      ? { text: 'Оружие готово', kind: 'success' }
      : { text: `Перезарядка оружия: ${m.timeToLeft} мс`, kind: 'warning' }
  }

  if ('from' in m && 'to' in m && 'cost' in m) {
    return {
      text: `"${m.from}" нанёс ${m.cost} по "${m.to}"`,
      kind: 'attack',
    }
  }

  if ('from' in m && 'to' in m && 'message' in m) {
    return {
      text: `${m.message} ("${m.from}" → "${m.to}")`,
      kind: 'success',
    }
  }

  if ('winner' in m && 'losser' in m) {
    return {
      text: `PvP: "${m.winner}" ${String(m.message ?? '').toLowerCase()} (против "${m.losser}")`,
      kind: 'result',
    }
  }

  if ('message' in m) {
    return { text: String(m.message), kind: 'error' }
  }

  return { text: `Неизвестное событие: ${JSON.stringify(msg)}`, kind: 'info' }
}
