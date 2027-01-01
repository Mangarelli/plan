import { useEffect, useState } from 'react'
import { pedir } from '../api.js'
import Enlace from '../componentes/Enlace.jsx'
import SoloOrganizadores from '../componentes/SoloOrganizadores.jsx'
import { fechaYHora } from '../formatos.js'

// Pestañas en el orden del mockup; cada estado viene del servidor, que lo decide el propio evento (RF-62).
// accion es el cambio de estado que puede hacer el organizador (CU-22), con el aviso que se muestra al terminar.
const ESTADOS = [
  {
    clave: 'ACTIVO',
    pestana: 'Activos',
    fila: 'Activo',
    accion: { ruta: 'inactivar', texto: 'Inactivar', aviso: 'quedó inactivo y ya no se muestra al público.' },
  },
  {
    clave: 'INACTIVO',
    pestana: 'Inactivos',
    fila: 'Inactivo',
    accion: { ruta: 'reactivar', texto: 'Reactivar', aviso: 'está activo y se muestra otra vez al público.' },
  },
  { clave: 'FINALIZADO', pestana: 'Finalizados', fila: 'Finalizado' },
  { clave: 'OCULTO', pestana: 'Ocultos', fila: 'Oculto' },
]

// CU-20 Consultar mis eventos: los eventos del organizador agrupados por estado.
// Las métricas del mockup son de CU-27 y la acción de destacar llega con su caso de uso.
export default function MisEventos() {
  return (
    <SoloOrganizadores motivo="Para ver tus eventos tenés que iniciar sesión." activo="eventos">
      <ListaDeMisEventos />
    </SoloOrganizadores>
  )
}

function ListaDeMisEventos() {
  const [eventos, setEventos] = useState(null)
  const [error, setError] = useState('')
  const [pestana, setPestana] = useState('ACTIVO')
  const [aviso, setAviso] = useState('')
  const [enviando, setEnviando] = useState(false)
  // Id del evento que se pidió eliminar y todavía no se confirmó
  const [porEliminar, setPorEliminar] = useState(null)

  useEffect(() => {
    pedir('/api/organizador/eventos')
      .then(setEventos)
      .catch((e) => setError(e.message))
  }, [])

  // CU-22: el servidor devuelve el evento con su nuevo estado, así que pasa a la otra pestaña
  const cambiarEstado = async (evento, accion) => {
    setEnviando(true)
    setError('')
    setAviso('')
    try {
      const cambiado = await pedir(`/api/organizador/eventos/${evento.id}/${accion.ruta}`, { metodo: 'POST' })
      setEventos(eventos.map((otro) => (otro.id === cambiado.id ? cambiado : otro)))
      setAviso(`"${cambiado.titulo}" ${accion.aviso}`)
    } catch (e) {
      setError(e.message)
    }
    setEnviando(false)
  }

  // CU-23: se llama recién después de confirmar, porque no se puede deshacer
  const eliminar = async (evento) => {
    setEnviando(true)
    setError('')
    setAviso('')
    try {
      await pedir(`/api/organizador/eventos/${evento.id}`, { metodo: 'DELETE' })
      setEventos(eventos.filter((otro) => otro.id !== evento.id))
      setAviso(`"${evento.titulo}" se eliminó.`)
    } catch (e) {
      setError(e.message)
    }
    setPorEliminar(null)
    setEnviando(false)
  }

  const cambiarPestana = (clave) => {
    setPestana(clave)
    setPorEliminar(null)
  }

  const delEstado = (clave) => (eventos ?? []).filter((evento) => evento.estado === clave)
  const visibles = delEstado(pestana)
  // Los eventos de una misma pestaña comparten el estado y, por lo tanto, la acción
  const { fila, accion } = ESTADOS.find((estado) => estado.clave === pestana)

  return (
    <section>
      <div className="encabezado-panel">
        <h1>Mis eventos</h1>
        <Enlace a="/organizador/publicar" className="boton">
          + Publicar evento
        </Enlace>
      </div>

      <div className="pestanas" role="tablist">
        {ESTADOS.map((estado) => (
          <button
            key={estado.clave}
            type="button"
            role="tab"
            aria-selected={estado.clave === pestana}
            className={estado.clave === pestana ? 'pestana actual' : 'pestana'}
            onClick={() => cambiarPestana(estado.clave)}
          >
            {estado.pestana} ({delEstado(estado.clave).length})
          </button>
        ))}
      </div>

      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
      {aviso && <p role="status">{aviso}</p>}
      {!error && eventos === null && <p className="suave">Cargando…</p>}
      {eventos !== null && visibles.length === 0 && (
        <p className="suave">No tenés eventos {ESTADOS.find((e) => e.clave === pestana).pestana.toLowerCase()}.</p>
      )}
      {visibles.length > 0 && (
        <table className="tabla-eventos">
          <thead>
            <tr>
              <th>Evento</th>
              <th>Fecha</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {visibles.map((evento) => (
              <tr key={evento.id}>
                <td>
                  {/* Solo los activos tienen ficha pública */}
                  {evento.estado === 'ACTIVO' ? <Enlace a={`/eventos/${evento.id}`}>{evento.titulo}</Enlace> : evento.titulo}
                </td>
                <td>{fechaYHora(evento.fechaInicio)}</td>
                <td>{fila}</td>
                <td>
                  {evento.id === porEliminar ? (
                    <ConfirmarEliminacion
                      enviando={enviando}
                      alConfirmar={() => eliminar(evento)}
                      alCancelar={() => setPorEliminar(null)}
                    />
                  ) : (
                    <div className="acciones">
                      {evento.editable && <Enlace a={`/organizador/eventos/${evento.id}/editar`}>Editar</Enlace>}
                      {accion && (
                        <button
                          type="button"
                          className="enlace"
                          disabled={enviando}
                          onClick={() => cambiarEstado(evento, accion)}
                        >
                          {accion.texto}
                        </button>
                      )}
                      <button
                        type="button"
                        className="enlace"
                        disabled={enviando}
                        onClick={() => setPorEliminar(evento.id)}
                      >
                        Eliminar
                      </button>
                    </div>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}

// Reemplaza a las acciones del evento. El foco queda en Cancelar, para no eliminar por error con el teclado
function ConfirmarEliminacion({ enviando, alConfirmar, alCancelar }) {
  return (
    <div role="group" aria-label="Confirmar la eliminación">
      <p className="pregunta">¿Eliminar este evento? No se puede deshacer.</p>
      <div className="acciones">
        <button type="button" className="enlace peligro" disabled={enviando} onClick={alConfirmar}>
          {enviando ? 'Eliminando…' : 'Sí, eliminar'}
        </button>
        <button type="button" className="enlace" disabled={enviando} onClick={alCancelar} autoFocus>
          Cancelar
        </button>
      </div>
    </div>
  )
}
