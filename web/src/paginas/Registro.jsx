import { useState } from 'react'
import { pedir } from '../api.js'
import Campo from '../componentes/Campo.jsx'
import Enlace from '../componentes/Enlace.jsx'
import { destinoSeguro, navegar } from '../navegacion.js'
import { useSesion } from '../sesion.js'

// CU-06 Registrarse. Las reglas (RF-01 a RF-04) las valida el servidor, que devuelve el mensaje de cada campo.
export default function Registro({ volver }) {
  const { abrir } = useSesion()
  const [datos, setDatos] = useState({ nombre: '', correo: '', contrasena: '', aceptaTerminos: false })
  const [errores, setErrores] = useState({})
  const [mensaje, setMensaje] = useState('')
  const [enviando, setEnviando] = useState(false)

  const cambiar = (evento) => {
    const { name, type, checked, value } = evento.target
    setDatos({ ...datos, [name]: type === 'checkbox' ? checked : value })
    setErrores({ ...errores, [name]: undefined })
  }

  const enviar = async (evento) => {
    evento.preventDefault()
    setEnviando(true)
    setMensaje('')
    try {
      abrir(await pedir('/api/cuentas', { metodo: 'POST', datos, publica: true }))
      navegar(destinoSeguro(volver), { reemplazar: true })
    } catch (error) {
      setErrores(error.campos ?? {})
      setMensaje(error.message)
      setEnviando(false)
    }
  }

  return (
    <section className="formulario">
      <h1>Crear una cuenta</h1>
      <form onSubmit={enviar} noValidate>
        <Campo etiqueta="Nombre" name="nombre" autoComplete="name" value={datos.nombre} onChange={cambiar} error={errores.nombre} />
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
          autoComplete="new-password"
          value={datos.contrasena}
          onChange={cambiar}
          ayuda="Al menos 8 caracteres, con letras y números."
          error={errores.contrasena}
        />
        <div className="campo">
          <label className="casilla">
            <input
              type="checkbox"
              name="aceptaTerminos"
              checked={datos.aceptaTerminos}
              onChange={cambiar}
              aria-invalid={errores.aceptaTerminos ? true : undefined}
            />
            <span>
              Acepto los{' '}
              <a href="/terminos" target="_blank" rel="noreferrer">
                términos de uso
              </a>{' '}
              y la{' '}
              <a href="/privacidad" target="_blank" rel="noreferrer">
                política de privacidad
              </a>
              .
            </span>
          </label>
          {errores.aceptaTerminos && <small className="error">{errores.aceptaTerminos}</small>}
        </div>
        {mensaje && (
          <p className="error" role="alert">
            {mensaje}
          </p>
        )}
        <button type="submit" className="boton" disabled={enviando}>
          {enviando ? 'Creando la cuenta…' : 'Crear la cuenta'}
        </button>
      </form>
      <p>
        ¿Ya tenés una cuenta? <Enlace a={volver ? `/ingresar?volver=${encodeURIComponent(volver)}` : '/ingresar'}>Ingresá</Enlace>
      </p>
    </section>
  )
}
