import { useEffect, useState } from 'react'
import { pedir } from '../api.js'
import Enlace from '../componentes/Enlace.jsx'
import FormularioDeEvento from '../componentes/FormularioDeEvento.jsx'
import SoloOrganizadores from '../componentes/SoloOrganizadores.jsx'

// CU-21 Editar un evento propio (RF-63): el mismo formulario de la publicación, completo con los datos del evento.
// El servidor decide si se puede editar: tiene que ser del organizador, estar activo o inactivo y no haber terminado.
export default function EditarEvento({ id }) {
  return (
    <SoloOrganizadores motivo="Para editar tus eventos tenés que iniciar sesión." activo="eventos">
      <EdicionDelEvento id={id} />
    </SoloOrganizadores>
  )
}

function EdicionDelEvento({ id }) {
  const [evento, setEvento] = useState(null)
  const [guardado, setGuardado] = useState(null)
  const [error, setError] = useState('')
  const ruta = `/api/organizador/eventos/${id}`

  useEffect(() => {
    let vigente = true
    pedir(ruta)
      .then((datos) => vigente && setEvento(datos))
      .catch((e) => vigente && setError(e.message))
    return () => {
      vigente = false
    }
  }, [ruta])

  const guardar = async (envio) => {
    setGuardado(await pedir(ruta, { metodo: 'PUT', datos: envio }))
  }

  if (error) {
    return (
      <section>
        <p className="error">{error}</p>
        <Enlace a="/organizador/eventos">Volver a mis eventos</Enlace>
      </section>
    )
  }
  if (!evento) return <p className="suave">Cargando…</p>
  if (guardado) return <CambiosGuardados evento={guardado} />

  return (
    <FormularioDeEvento
      titulo="Editar evento"
      boton="Guardar cambios"
      botonEnviando="Guardando…"
      evento={evento}
      alGuardar={guardar}
    />
  )
}

function CambiosGuardados({ evento }) {
  return (
    <section className="aviso">
      <h1>Guardamos los cambios</h1>
      <p>
        <strong>{evento.titulo}</strong> quedó actualizado.
      </p>
      <div className="acciones">
        <Enlace a="/organizador/eventos" className="boton">
          Ver mis eventos
        </Enlace>
        {/* Solo los activos tienen ficha pública */}
        {evento.estado === 'ACTIVO' && (
          <Enlace a={`/eventos/${evento.id}`} className="boton secundario">
            Ver la ficha
          </Enlace>
        )}
      </div>
    </section>
  )
}
