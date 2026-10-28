import { useEffect, useState } from 'react'

// Página inicial provisoria: comprueba que la aplicación web llega al servidor a través de /api
export default function App() {
  const [servidor, setServidor] = useState('consultando')

  useEffect(() => {
    fetch('/api/salud')
      .then((respuesta) => (respuesta.ok ? respuesta.json() : Promise.reject(respuesta.status)))
      .then((datos) => setServidor(datos.estado === 'ok' ? 'conectado' : 'con problemas'))
      .catch(() => setServidor('sin conexión'))
  }, [])

  return (
    <main style={{ padding: 16, maxWidth: 480, margin: '0 auto' }}>
      <h1 style={{ letterSpacing: 4 }}>PLAN</h1>
      <p>Eventos y actividades de todo Uruguay.</p>
      <p style={{ color: 'var(--texto-suave)' }}>Servidor: {servidor}</p>
    </main>
  )
}
