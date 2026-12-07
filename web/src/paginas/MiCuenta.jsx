import { useEffect, useState } from 'react'
import { pedir } from '../api.js'
import Enlace from '../componentes/Enlace.jsx'
import RequiereSesion from '../componentes/RequiereSesion.jsx'
import { useSesion } from '../sesion.js'

const NOMBRES_DE_ROL = { USUARIO: 'Usuario registrado', ORGANIZADOR: 'Organizador', ADMINISTRADOR: 'Administrador' }

// Datos de la cuenta y, para los usuarios comunes, el perfil de organizador (CU-18) y la eliminación de la cuenta (CU-10)
export default function MiCuenta() {
  return (
    <RequiereSesion motivo="Para ver tu cuenta tenés que iniciar sesión.">
      <DatosDeLaCuenta />
    </RequiereSesion>
  )
}

function DatosDeLaCuenta() {
  const { usuario } = useSesion()
  return (
    <section>
      <h1>Mi cuenta</h1>
      <dl className="datos">
        <dt>Nombre</dt>
        <dd>{usuario.nombre}</dd>
        <dt>Correo electrónico</dt>
        <dd>{usuario.correo}</dd>
        <dt>Tipo de cuenta</dt>
        <dd>{usuario.roles.map((rol) => NOMBRES_DE_ROL[rol] ?? rol).join(' y ')}</dd>
      </dl>
      {usuario.roles.includes('ORGANIZADOR') && <PerfilDeOrganizador />}
      {usuario.roles.includes('USUARIO') && !usuario.roles.includes('ORGANIZADOR') && <InvitacionAOrganizar />}
      {usuario.roles.includes('USUARIO') && (
        <p className="eliminar-cuenta">
          <Enlace a="/mi-cuenta/eliminar">Eliminar mi cuenta</Enlace>
        </p>
      )}
    </section>
  )
}

function InvitacionAOrganizar() {
  return (
    <section className="aviso">
      <h2>¿Organizás eventos?</h2>
      <p>Activá tu perfil de organizador para publicar tus eventos y que la gente te contacte por WhatsApp.</p>
      <Enlace a="/mi-cuenta/organizador" className="boton">
        Activar perfil de organizador
      </Enlace>
    </section>
  )
}

function PerfilDeOrganizador() {
  const [perfil, setPerfil] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    pedir('/api/organizador/perfil')
      .then(setPerfil)
      .catch((e) => setError(e.message))
  }, [])

  return (
    <section className="aviso">
      <h2>Perfil de organizador</h2>
      {error && <p className="error">{error}</p>}
      {!perfil && !error && <p className="suave">Cargando…</p>}
      {perfil && (
        <>
          {perfil.fotoUrl && <img className="foto-perfil" src={perfil.fotoUrl} alt="Foto del perfil" />}
          <dl className="datos">
            <dt>Nombre público</dt>
            <dd>{perfil.nombrePublico}</dd>
            <dt>Descripción</dt>
            <dd>{perfil.descripcion ?? <span className="suave">Sin descripción</span>}</dd>
            <dt>WhatsApp</dt>
            <dd>{perfil.whatsapp}</dd>
          </dl>
          <div className="acciones">
            <Enlace a="/organizador/eventos" className="boton">
              Mis eventos
            </Enlace>
            <Enlace a="/organizador/publicar" className="boton secundario">
              Publicar evento
            </Enlace>
            <Enlace a="/mi-cuenta/organizador" className="boton secundario">
              Editar perfil
            </Enlace>
          </div>
        </>
      )}
    </section>
  )
}
