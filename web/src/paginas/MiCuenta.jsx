import RequiereSesion from '../componentes/RequiereSesion.jsx'
import { useSesion } from '../sesion.js'

const NOMBRES_DE_ROL = { USUARIO: 'Usuario registrado', ORGANIZADOR: 'Organizador', ADMINISTRADOR: 'Administrador' }

// Datos de la cuenta. Por ahora solo los muestra; la edición del perfil y la eliminación de la cuenta llegan con
// sus casos de uso.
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
    </section>
  )
}
