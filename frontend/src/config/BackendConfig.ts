export interface BackendConfigOptions {
  host?: string
  port?: number
  secure?: boolean
}

/**
 * Адрес бекенда для клиента.
 * Задаётся через env-переменные Vite:
 *   VITE_BACKEND_HOST, VITE_BACKEND_PORT, VITE_BACKEND_SECURE
 * или через options (для тестов/переопределения).
 */
export class BackendConfig {
  readonly host: string
  readonly port: number
  readonly secure: boolean

  constructor(options: BackendConfigOptions = {}) {
    this.host = options.host ?? 'localhost'
    this.port = options.port ?? 8080
    this.secure = options.secure ?? false
  }

  static fromEnv(): BackendConfig {
    const env = import.meta.env
    const port = Number(env.VITE_BACKEND_PORT)
    return new BackendConfig({
      host: env.VITE_BACKEND_HOST || 'localhost',
      port: Number.isFinite(port) && port > 0 ? port : 8080,
      secure: String(env.VITE_BACKEND_SECURE ?? 'false') === 'true',
    })
  }

  get scheme(): 'http' | 'https' {
    return this.secure ? 'https' : 'http'
  }

  get wsScheme(): 'ws' | 'wss' {
    return this.secure ? 'wss' : 'ws'
  }

  /** Например: http://localhost:8080 */
  get origin(): string {
    return `${this.scheme}://${this.host}:${this.port}`
  }

  /** STOMP endpoint: ws://localhost:8080/ws-game/websocket */
  get wsUrl(): string {
    return `${this.wsScheme}://${this.host}:${this.port}/ws-game/websocket`
  }

  get loginUrl(): string {
    return `${this.origin}/login`
  }

  get logoutUrl(): string {
    return `${this.origin}/logout`
  }

  toString(): string {
    return this.origin
  }
}

export const backendConfig = BackendConfig.fromEnv()
