export async function login(username: string, password: string): Promise<void> {
  const body = new URLSearchParams({ username, password })
  const res = await fetch('/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body,
    redirect: 'follow',
  })

  // Успешный логин: редирект на "/", ошибка: редирект на "/login?..."
  if (res.url.includes('/login')) {
    throw new Error('Неверный логин или пароль')
  }
}

export async function logout(): Promise<void> {
  try {
    await fetch('/logout', { method: 'POST', redirect: 'follow' })
  } catch {
    // сессия уже могла истечь
  }
}
