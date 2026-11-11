import { useState } from 'react'
import { pedir } from '../api.js'
import Campo from '../componentes/Campo.jsx'
import Enlace from '../componentes/Enlace.jsx'
import RequiereSesion from '../componentes/RequiereSesion.jsx'
import { navegar } from '../navegacion.js'
import { useSesion } from '../sesion.js'

// CU-10 Eliminar la cuenta: explica qué se borra y pide la contraseña para confirmar (RF-11)
export default function EliminarCuenta() {
  return (
    <RequiereSesion motivo="Para eliminar tu cuenta tenés que iniciar sesión.">
      <ConfirmacionDeEliminacion />
    </RequiereSesion>
  )
}

function ConfirmacionDeEliminacion() {
  const { usuario, cerrar } = useSesion()
  const [contrasena, setContrasena] = useState('')
  const [errores, setErrores] = useState({})
  const [mensaje, setMensaje] = useState('')
  const [enviando, setEnviando] = useState(false)
  const esOrganizador = usuario.roles.includes('ORGANIZADOR')

  const cambiar = (evento) => {
    setContrasena(evento.target.value)
    setErrores({})
  }

  const eliminar = async (evento) => {
    evento.preventDefault()
    setEnviando(true)
    setMensaje('')
    try {
      await pedir('/api/cuentas/yo', { metodo: 'DELETE', datos: { contrasena } })
      // La cuenta ya no existe: se descarta el token
      cerrar()
      navegar('/cuenta-eliminada', { reemplazar: true })
    } catch (error) {
      setErrores(error.campos ?? {})
      setMensaje(error.message)
      setEnviando(false)
    }
  }

  return (
    <section className="formulario">
      <h1>Eliminar mi cuenta</h1>
      <p>Esta acción no se puede deshacer. Se borran:</p>
      <ul>
        <li>Tus datos: nombre, correo y contraseña.</li>
        <li>Tus "me gusta", tu calendario, los organizadores que seguís y tus notificaciones.</li>
        {esOrganizador && <li>Tu perfil de organizador y todos tus eventos, incluidos los que estén destacados.</li>}
      </ul>
      <form onSubmit={eliminar} noValidate>
        <Campo
          etiqueta="Contraseña"
          name="contrasena"
          type="password"
          autoComplete="current-password"
          value={contrasena}
          onChange={cambiar}
          ayuda="Ingresá tu contraseña para confirmar."
          error={errores.contrasena}
        />
        {mensaje && !errores.contrasena && (
          <p className="error" role="alert">
            {mensaje}
          </p>
        )}
        <button type="submit" className="boton peligro" disabled={enviando}>
          {enviando ? 'Eliminando…' : 'Eliminar mi cuenta definitivamente'}
        </button>
      </form>
      <p>
        <Enlace a="/mi-cuenta">Cancelar y volver a mi cuenta</Enlace>
      </p>
    </section>
  )
}
