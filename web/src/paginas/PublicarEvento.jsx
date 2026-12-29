import { useState } from 'react'
import { pedir } from '../api.js'
import Enlace from '../componentes/Enlace.jsx'
import FormularioDeEvento from '../componentes/FormularioDeEvento.jsx'
import SoloOrganizadores from '../componentes/SoloOrganizadores.jsx'

// CU-19 Publicar un evento. Las reglas (datos obligatorios, fechas, ubicación) las valida el servidor, que devuelve
// el error de cada campo.
export default function PublicarEvento() {
  const [publicado, setPublicado] = useState(null)

  const publicar = async (envio) => {
    setPublicado(await pedir('/api/organizador/eventos', { metodo: 'POST', datos: envio }))
  }

  return (
    <SoloOrganizadores motivo="Para publicar eventos tenés que iniciar sesión." activo="publicar">
      {publicado ? (
        <EventoPublicado evento={publicado} alPublicarOtro={() => setPublicado(null)} />
      ) : (
        <FormularioDeEvento
          titulo="Publicar evento"
          boton="Publicar evento"
          botonEnviando="Publicando…"
          alGuardar={publicar}
        />
      )}
    </SoloOrganizadores>
  )
}

function EventoPublicado({ evento, alPublicarOtro }) {
  const fecha = new Date(evento.fechaInicio).toLocaleString('es-UY', { dateStyle: 'full', timeStyle: 'short', hourCycle: 'h23' })
  return (
    <section className="aviso">
      {evento.portada && <img className="portada-publicada" src={evento.portada} alt={`Portada de ${evento.titulo}`} />}
      <h1>Tu evento se publicó</h1>
      <p>
        <strong>{evento.titulo}</strong> ya está activo en {evento.departamento}, el {fecha}.
      </p>
      <div className="acciones">
        <Enlace a="/organizador/eventos" className="boton secundario">
          Ver mis eventos
        </Enlace>
        <button type="button" className="boton" onClick={alPublicarOtro}>
          Publicar otro evento
        </button>
      </div>
    </section>
  )
}
