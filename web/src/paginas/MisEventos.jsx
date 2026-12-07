import { useEffect, useState } from 'react'
import { pedir } from '../api.js'
import Enlace from '../componentes/Enlace.jsx'
import PanelDelOrganizador from '../componentes/PanelDelOrganizador.jsx'
import RequiereSesion from '../componentes/RequiereSesion.jsx'
import { fechaYHora } from '../formatos.js'
import { useSesion } from '../sesion.js'

// Pestañas en el orden del mockup; cada estado viene del servidor, que lo decide el propio evento (RF-62)
const ESTADOS = [
  { clave: 'ACTIVO', pestana: 'Activos', fila: 'Activo' },
  { clave: 'INACTIVO', pestana: 'Inactivos', fila: 'Inactivo' },
  { clave: 'FINALIZADO', pestana: 'Finalizados', fila: 'Finalizado' },
  { clave: 'OCULTO', pestana: 'Ocultos', fila: 'Oculto' },
]

// CU-20 Consultar mis eventos: los eventos del organizador agrupados por estado.
// Las métricas del mockup son de CU-27 y las acciones (editar, inactivar, eliminar, destacar) llegan con sus casos de uso.
export default function MisEventos() {
  return (
    <RequiereSesion motivo="Para ver tus eventos tenés que iniciar sesión.">
      <SoloOrganizadores />
    </RequiereSesion>
  )
}

function SoloOrganizadores() {
  const { usuario } = useSesion()
  if (!usuario.roles.includes('ORGANIZADOR')) {
    return (
      <section className="aviso">
        <h1>Activá tu perfil de organizador</h1>
        <p>Para publicar y gestionar eventos primero tenés que activar tu perfil de organizador.</p>
        <Enlace a="/mi-cuenta/organizador" className="boton">
          Activar perfil de organizador
        </Enlace>
      </section>
    )
  }
  return (
    <PanelDelOrganizador activo="eventos">
      <ListaDeMisEventos />
    </PanelDelOrganizador>
  )
}

function ListaDeMisEventos() {
  const [eventos, setEventos] = useState(null)
  const [error, setError] = useState('')
  const [pestana, setPestana] = useState('ACTIVO')

  useEffect(() => {
    pedir('/api/organizador/eventos')
      .then(setEventos)
      .catch((e) => setError(e.message))
  }, [])

  const delEstado = (clave) => (eventos ?? []).filter((evento) => evento.estado === clave)
  const visibles = delEstado(pestana)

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
            onClick={() => setPestana(estado.clave)}
          >
            {estado.pestana} ({delEstado(estado.clave).length})
          </button>
        ))}
      </div>

      {error && <p className="error">{error}</p>}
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
                <td>{ESTADOS.find((e) => e.clave === evento.estado)?.fila}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
