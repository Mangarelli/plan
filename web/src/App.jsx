import Enlace from './componentes/Enlace.jsx'
import { navegar, useUbicacion } from './navegacion.js'
import IniciarSesion from './paginas/IniciarSesion.jsx'
import Inicio from './paginas/Inicio.jsx'
import EliminarCuenta from './paginas/EliminarCuenta.jsx'
import MiCuenta from './paginas/MiCuenta.jsx'
import PerfilOrganizador from './paginas/PerfilOrganizador.jsx'
import Registro from './paginas/Registro.jsx'
import ProveedorDeSesion from './componentes/ProveedorDeSesion.jsx'
import { useSesion } from './sesion.js'

export default function App() {
  return (
    <ProveedorDeSesion>
      <Encabezado />
      <main>
        <Pantalla />
      </main>
    </ProveedorDeSesion>
  )
}

function Pantalla() {
  const { ruta, parametros } = useUbicacion()
  const volver = parametros.get('volver')
  switch (ruta) {
    case '/':
      return <Inicio />
    case '/registrarse':
      return <Registro volver={volver} />
    case '/ingresar':
      return <IniciarSesion volver={volver} />
    case '/mi-cuenta':
      return <MiCuenta />
    case '/mi-cuenta/organizador':
      return <PerfilOrganizador />
    case '/mi-cuenta/eliminar':
      return <EliminarCuenta />
    case '/cuenta-eliminada':
      return (
        <section>
          <h1>Tu cuenta se eliminó</h1>
          <p>Borramos tu cuenta y tus datos. Gracias por haber usado PLAN.</p>
          <Enlace a="/">Ir al inicio</Enlace>
        </section>
      )
    default:
      return (
        <section>
          <h1>No encontramos esta página</h1>
          <Enlace a="/">Ir al inicio</Enlace>
        </section>
      )
  }
}

function Encabezado() {
  const { usuario, cerrar } = useSesion()
  const cerrarSesion = () => {
    cerrar()
    navegar('/')
  }
  return (
    <header className="encabezado">
      <Enlace a="/" className="logo">
        PLAN
      </Enlace>
      <nav>
        {usuario ? (
          <>
            <Enlace a="/mi-cuenta">Mi cuenta</Enlace>
            <button type="button" className="enlace" onClick={cerrarSesion}>
              Cerrar sesión
            </button>
          </>
        ) : (
          <>
            <Enlace a="/ingresar">Ingresar</Enlace>
            <Enlace a="/registrarse" className="boton">
              Crear cuenta
            </Enlace>
          </>
        )}
      </nav>
    </header>
  )
}
