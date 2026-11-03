import { rutaParaIngresar, useSesion } from '../sesion.js'
import Enlace from './Enlace.jsx'

// Muestra el contenido solo con la sesión iniciada; si no, pide ingresar o crear una cuenta (RF-12)
export default function RequiereSesion({ motivo, children }) {
  const { usuario, cargando } = useSesion()
  if (cargando) return <p className="suave">Cargando…</p>
  if (usuario) return children
  const volver = window.location.pathname + window.location.search
  return (
    <section className="aviso">
      <h1>Necesitás una cuenta</h1>
      <p>{motivo}</p>
      <div className="acciones">
        <Enlace a={rutaParaIngresar(volver)} className="boton">
          Ingresar
        </Enlace>
        <Enlace a={`/registrarse?volver=${encodeURIComponent(volver)}`} className="boton secundario">
          Crear una cuenta
        </Enlace>
      </div>
    </section>
  )
}
