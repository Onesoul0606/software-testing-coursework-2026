import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      '/api/v1': process.env.DRONE_SERVICE_URL || 'http://localhost:8080',
      '/api/areas': process.env.AREA_EDITOR_URL || 'http://localhost:8081',
    },
  },
})

