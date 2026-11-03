import { useState } from 'react'
import { pedir } from '../api.js'
import Campo from '../componentes/Campo.jsx'
import Enlace from '../componentes/Enlace.jsx'
import { destinoSeguro, navegar } from '../navegacion.js'
import { useSesion } from '../sesion.js'

// CU-07 Iniciar sesión. Al ingresar se vuelve a la pantalla desde la que se pidió el inicio de sesión (RF-12).
export default function IniciarSesion({ volver }) {
  const { abrir } = useSesion()
  const [datos, setDatos] = useState({ correo: '', contrasena: '' })
  const [errores, setErrores] = useState({})
  const [mensaje, setMensaje] = useState('')
  const [enviando, setEnviando] = useState(false)

  const cambiar = (evento) => {
    setDatos({ ...datos, [evento.target.name]: evento.target.value })
    setErrores({ ...errores, [evento.target.name]: undefined })
  }

  const enviar = async (evento) => {
    evento.preventDefault()
    setEnviando(true)
    setMensaje('')
    try {
      abrir(await pedir('/api/cuentas/sesion', { metodo: 'POST', datos, publica: true }))
      navegar(destinoSeguro(volver), { reemplazar: true })
    } catch (error) {
      setErrores(error.campos ?? {})
      setMensaje(error.message)
      setEnviando(false)
    }
  }

  return (
    <section className="formulario">
      <h1>Ingresar</h1>
      <form onSubmit={enviar} noValidate>
        <Campo
          etiqueta="Correo electrónico"
          name="correo"
          type="email"
          autoComplete="email"
          value={datos.correo}
          onChange={cambiar}
          error={errores.correo}
        />
        <Campo
          etiqueta="Contraseña"
          name="contrasena"
          type="password"
          autoComplete="current-password"
          value={datos.contrasena}
          onChange={cambiar}
          error={errores.contrasena}
        />
        {mensaje && (
          <p className="error" role="alert">
            {mensaje}
          </p>
        )}
        <button type="submit" className="boton" disabled={enviando}>
          {enviando ? 'Ingresando…' : 'Ingresar'}
        </button>
      </form>
      <p>
        ¿No tenés una cuenta?{' '}
        <Enlace a={volver ? `/registrarse?volver=${encodeURIComponent(volver)}` : '/registrarse'}>Creá una</Enlace>
      </p>
    </section>
  )
}
