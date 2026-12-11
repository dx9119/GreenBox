import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/ws-game': { target: 'ws://localhost:8080', ws: true },
      '/login': { target: 'http://localhost:8080' },
      '/logout': { target: 'http://localhost:8080' },
    },
  },
})
