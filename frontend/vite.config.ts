import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Адрес бекенда задаётся на клиенте: src/config/BackendConfig.ts
// (env-переменные VITE_BACKEND_HOST / VITE_BACKEND_PORT / VITE_BACKEND_SECURE)
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
  },
})
