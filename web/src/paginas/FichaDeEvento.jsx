import { useEffect, useState } from 'react'
import { pedir } from '../api.js'
import Enlace from '../componentes/Enlace.jsx'
import MapaDeUbicacion from '../componentes/mapa/MapaDeUbicacion.jsx'
import { dia, hora, precio } from '../formatos.js'

// CU-03 Ver la ficha del evento: cualquiera la ve, sin cuenta (RF-22 a RF-24). Sigue el mockup de la ficha.
// Los botones de "me gusta", calendario, WhatsApp, seguir y reportar llegan con sus casos de uso.
export default function FichaDeEvento({ id }) {
  const [evento, setEvento] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    let vigente = true
    pedir(`/api/eventos/${id}`, { publica: true })
      .then((datos) => vigente && setEvento(datos))
      .catch((e) => vigente && setError(e.message))
    return () => {
      vigente = false
    }
  }, [id])

  if (error) {
    return (
      <section>
        <p className="error">{error}</p>
        <Enlace a="/">Ver los eventos de tu departamento</Enlace>
      </section>
    )
  }
  if (!evento) return <p className="suave">Cargando…</p>

  const imagenes = [evento.portada, ...evento.galeria].filter(Boolean)

  return (
    <article className="ficha">
      <Enlace a="/" className="volver">
        ‹ Volver
      </Enlace>
      {imagenes.length > 0 && <Galeria imagenes={imagenes} titulo={evento.titulo} />}

      <span className="etiqueta-categoria">{evento.categoria}</span>
      <h1>{evento.titulo}</h1>
      <p className="suave">
        {dia(evento.fechaInicio)} · {hora(evento.fechaInicio)}
        {evento.fechaFin && ` a ${mismoDia(evento) ? hora(evento.fechaFin) : `${dia(evento.fechaFin)} · ${hora(evento.fechaFin)}`}`}
      </p>
      <p className="suave">
        {evento.gratuito ? 'Entrada gratis' : `Entrada ${precio(evento)}`} ·{' '}
        {evento.direccion ? `${evento.direccion}, ${evento.departamento}` : evento.departamento}
      </p>

      <MapaDeUbicacion latitud={evento.latitud} longitud={evento.longitud} titulo={evento.titulo} />

      {evento.descripcion && <p className="descripcion">{evento.descripcion}</p>}

      <p className="organizador">
        Organiza <strong>{evento.organizador}</strong>
      </p>

      {evento.enlaces.length > 0 && (
        <ul className="enlaces-externos">
          {evento.enlaces.map((enlace) => (
            <li key={enlace.url}>
              <a href={enlace.url} target="_blank" rel="noopener noreferrer">
                {enlace.descripcion ?? enlace.url} ↗
              </a>
            </li>
          ))}
        </ul>
      )}
    </article>
  )
}

function mismoDia(evento) {
  return evento.fechaInicio.slice(0, 10) === evento.fechaFin.slice(0, 10)
}

// La portada y la galería, una a la vez, con puntos para pasar de una a otra como en el mockup
function Galeria({ imagenes, titulo }) {
  const [actual, setActual] = useState(0)
  return (
    <div className="galeria-ficha">
      <img src={imagenes[actual]} alt={`${titulo}, imagen ${actual + 1} de ${imagenes.length}`} />
      {imagenes.length > 1 && (
        <div className="puntos">
          {imagenes.map((imagen, indice) => (
            <button
              key={imagen}
              type="button"
              className={indice === actual ? 'punto actual' : 'punto'}
              aria-label={`Ver la imagen ${indice + 1}`}
              aria-current={indice === actual ? 'true' : undefined}
              onClick={() => setActual(indice)}
            />
          ))}
        </div>
      )}
    </div>
  )
}
