import { useSesion } from '../sesion.js'
import Enlace from './Enlace.jsx'
import PanelDelOrganizador from './PanelDelOrganizador.jsx'
import RequiereSesion from './RequiereSesion.jsx'

// Pantallas del panel del organizador: exigen la sesión iniciada y el perfil de organizador activo.
// activo es la sección marcada en la barra lateral.
export default function SoloOrganizadores({ motivo, activo, children }) {
  return (
    <RequiereSesion motivo={motivo}>
      <ConPerfilDeOrganizador activo={activo}>{children}</ConPerfilDeOrganizador>
    </RequiereSesion>
  )
}

function ConPerfilDeOrganizador({ activo, children }) {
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
  return <PanelDelOrganizador activo={activo}>{children}</PanelDelOrganizador>
}
