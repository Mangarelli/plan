import { useEffect, useState } from 'react'

// Página inicial provisoria, hasta que llegue el listado de eventos: comprueba que la aplicación web llega al
// servidor a través de /api
export default function Inicio() {
  const [servidor, setServidor] = useState('consultando')

  useEffect(() => {
    fetch('/api/salud')
      .then((respuesta) => (respuesta.ok ? respuesta.json() : Promise.reject(respuesta.status)))
      .then((datos) => setServidor(datos.estado === 'ok' ? 'conectado' : 'con problemas'))
      .catch(() => setServidor('sin conexión'))
  }, [])

  return (
    <section>
      <p>Eventos y actividades de todo Uruguay.</p>
      <p className="suave">Servidor: {servidor}</p>
    </section>
  )
}
