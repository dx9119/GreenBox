export interface BackendConfigOptions {
  /** null = same-origin: адрес берётся из адреса страницы (режим за Caddy) */
  host?: string | null
  port?: number
  secure?: boolean
}

/**
 * Адрес бекенда для клиента.
 * Задаётся через env-переменные Vite:
 *   VITE_BACKEND_HOST — 'localhost' (по умолчанию), любой хост,
 *                       либо 'same-origin' (адрес страницы, режим docker-compose)
 *   VITE_BACKEND_PORT, VITE_BACKEND_SECURE
 * или через options (для тестов/переопределения).
 */
export class BackendConfig {
  readonly host: string | null
  readonly port: number
  readonly secure: boolean

  constructor(options: BackendConfigOptions = {}) {
    this.host = options.host === undefined ? 'localhost' : options.host
    this.port = options.port ?? 8080
    this.secure = options.secure ?? false
  }

  static fromEnv(): BackendConfig {
    const env = import.meta.env
    if (env.VITE_BACKEND_HOST === 'same-origin') {
      return new BackendConfig({ host: null })
    }
    const port = Number(env.VITE_BACKEND_PORT)
    return new BackendConfig({
      host: env.VITE_BACKEND_HOST || 'localhost',
      port: Number.isFinite(port) && port > 0 ? port : 8080,
      secure: String(env.VITE_BACKEND_SECURE ?? 'false') === 'true',
    })
  }

  get sameOrigin(): boolean {
    return this.host === null
  }

  get scheme(): 'http' | 'https' {
    if (this.sameOrigin) {
      return window.location.protocol === 'https:' ? 'https' : 'http'
    }
    return this.secure ? 'https' : 'http'
  }

  get wsScheme(): 'ws' | 'wss' {
    return this.scheme === 'https' ? 'wss' : 'ws'
  }

  /** Например: http://localhost:8080 или https://localhost (same-origin) */
  get origin(): string {
    if (this.sameOrigin) return window.location.origin
    return `${this.scheme}://${this.host}:${this.port}`
  }

  /** STOMP endpoint: ws(s)://<адрес>/ws-game/websocket */
  get wsUrl(): string {
    if (this.sameOrigin) {
      return `${this.wsScheme}://${window.location.host}/ws-game/websocket`
    }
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
