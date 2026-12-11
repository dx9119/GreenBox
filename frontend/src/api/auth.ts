import { backendConfig } from '../config/BackendConfig'

export async function login(username: string, password: string): Promise<void> {
  const body = new URLSearchParams({ username, password })
  const res = await fetch(backendConfig.loginUrl, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body,
    credentials: 'include',
    redirect: 'follow',
  })

  // Успешный логин: редирект на "/", ошибка: редирект на "/login?..."
  if (res.url.includes('/login')) {
    throw new Error('Неверный логин или пароль')
  }
}

export async function logout(): Promise<void> {
  try {
    await fetch(backendConfig.logoutUrl, {
      method: 'POST',
      credentials: 'include',
      redirect: 'follow',
    })
  } catch {
    // сессия уже могла истечь
  }
}
