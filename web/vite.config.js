import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // En desarrollo, las solicitudes a /api van al servidor de Spring Boot, igual que con CloudFront en AWS
    proxy: {
      // API_URL permite apuntar a un servidor en otro puerto
      '/api': process.env.API_URL ?? 'http://localhost:8080',
      // Imágenes subidas, que en el entorno local guarda y muestra el servidor
      '/archivos': process.env.API_URL ?? 'http://localhost:8080',
    },
  },
})
