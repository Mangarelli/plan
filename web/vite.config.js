import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // En desarrollo, las solicitudes a /api van al servidor de Spring Boot, igual que con CloudFront en AWS
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
