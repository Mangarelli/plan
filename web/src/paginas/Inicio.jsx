import { useEffect, useState } from 'react'
import { pedir } from '../api.js'
import Enlace from '../componentes/Enlace.jsx'
import { fechaYHora, precio } from '../formatos.js'

const CLAVE_DEPARTAMENTO = 'plan.departamento'
const DEPARTAMENTO_INICIAL = 'Montevideo'

// El departamento elegido se recuerda en el navegador, para no tener que elegirlo en cada visita
function departamentoGuardado() {
  try {
    return localStorage.getItem(CLAVE_DEPARTAMENTO)
  } catch {
    return null
  }
}

function guardarDepartamento(id) {
  try {
    localStorage.setItem(CLAVE_DEPARTAMENTO, id)
  } catch {
    // Sin almacenamiento, se vuelve a elegir en la próxima visita
  }
}

// CU-01 Consultar eventos del departamento: cualquiera ve, sin cuenta, los eventos vigentes del departamento elegido
export default function Inicio() {
  const [departamentos, setDepartamentos] = useState([])
  const [departamentoId, setDepartamentoId] = useState(departamentoGuardado)
  const [eventos, setEventos] = useState(null)
  const [error, setError] = useState('')

  // 1. Cargar los 19 departamentos y, si no hay uno elegido, empezar por Montevideo (RF-13)
  useEffect(() => {
    pedir('/api/departamentos', { publica: true })
      .then((lista) => {
        setDepartamentos(lista)
        setDepartamentoId((actual) => actual ?? String(lista.find((d) => d.nombre === DEPARTAMENTO_INICIAL)?.id ?? lista[0].id))
      })
      .catch((e) => setError(e.message))
  }, [])

  // 2. Cada vez que cambia el departamento, pedir sus eventos (RF-14)
  useEffect(() => {
    if (!departamentoId) return
    let vigente = true
    pedir(`/api/eventos?departamentoId=${departamentoId}`, { publica: true })
      .then((lista) => vigente && setEventos(lista))
      .catch((e) => vigente && setError(e.message))
    return () => {
      vigente = false
    }
  }, [departamentoId])

  const elegir = (evento) => {
    setEventos(null)
    setError('')
    setDepartamentoId(evento.target.value)
    guardarDepartamento(evento.target.value)
  }

  const nombreDelDepartamento = departamentos.find((d) => String(d.id) === departamentoId)?.nombre

  return (
    <section className="inicio">
      <label className="selector-departamento">
        <span>Departamento:</span>
        <select value={departamentoId ?? ''} onChange={elegir}>
          {departamentos.map((d) => (
            <option key={d.id} value={d.id}>
              {d.nombre}
            </option>
          ))}
        </select>
      </label>

      <h1>Próximos eventos</h1>
      {error && <p className="error">{error}</p>}
      {!error && eventos === null && <p className="suave">Cargando…</p>}
      {eventos?.length === 0 && (
        <p className="suave">Por ahora no hay eventos próximos en {nombreDelDepartamento}.</p>
      )}
      {eventos?.length > 0 && (
        <ul className="lista-eventos">
          {eventos.map((evento) => (
            <li key={evento.id}>
              <TarjetaDeEvento evento={evento} />
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

function TarjetaDeEvento({ evento }) {
  return (
    <Enlace a={`/eventos/${evento.id}`} className="tarjeta-evento">
      {evento.portada ? (
        <img src={evento.portada} alt="" loading="lazy" />
      ) : (
        <div className="sin-imagen" aria-hidden="true" />
      )}
      <div>
        <span className="etiqueta-categoria">{evento.categoria}</span>
        <h2>{evento.titulo}</h2>
        <p className="suave">
          {fechaYHora(evento.fechaInicio)} · {precio(evento)}
        </p>
        {evento.direccion && <p className="suave">{evento.direccion}</p>}
      </div>
    </Enlace>
  )
}
