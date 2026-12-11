import { useState } from 'react'
import { LoginForm } from './components/LoginForm'
import { GameView } from './components/GameView'

export default function App() {
  const [authed, setAuthed] = useState(false)

  if (!authed) {
    return <LoginForm onLoggedIn={() => setAuthed(true)} />
  }
  return <GameView onLoggedOut={() => setAuthed(false)} />
}
