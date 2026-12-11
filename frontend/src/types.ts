export interface Position {
  x: number
  y: number
  z: number
}

export interface PlayerInfo {
  name: string
  HP: number
  winCount: number
  speed: number
  position: { x: number; y: number; z: number }
}

export interface PlayerGL {
  id: number
  name: string
  HP: number
  baseDamage: number
  balance: number
  speed: number
  equippedWeaponId: number | null
  deathCount: number
  winCount: number
  playerState: string
  position: Position
}
