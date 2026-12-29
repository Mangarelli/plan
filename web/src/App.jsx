import Enlace from './componentes/Enlace.jsx'
import { navegar, useUbicacion } from './navegacion.js'
import IniciarSesion from './paginas/IniciarSesion.jsx'
import Inicio from './paginas/Inicio.jsx'
import EditarEvento from './paginas/EditarEvento.jsx'
import EliminarCuenta from './paginas/EliminarCuenta.jsx'
import FichaDeEvento from './paginas/FichaDeEvento.jsx'
import MiCuenta from './paginas/MiCuenta.jsx'
import MisEventos from './paginas/MisEventos.jsx'
import Normas from './paginas/Normas.jsx'
import PerfilOrganizador from './paginas/PerfilOrganizador.jsx'
import PublicarEvento from './paginas/PublicarEvento.jsx'
import Privacidad from './paginas/Privacidad.jsx'
import Registro from './paginas/Registro.jsx'
import Terminos from './paginas/Terminos.jsx'
import ProveedorDeSesion from './componentes/ProveedorDeSesion.jsx'
import { useSesion } from './sesion.js'

export default function App() {
  return (
    <ProveedorDeSesion>
      <Encabezado />
      <Principal />
      <Pie />
    </ProveedorDeSesion>
  )
}

// Las pantallas del organizador, como el formulario de publicación, usan el ancho de una computadora
function Principal() {
  const { ruta } = useUbicacion()
  return (
    <main className={ruta.startsWith('/organizador') ? 'ancho' : undefined}>
      <Pantalla />
    </main>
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
    case '/organizador/eventos':
      return <MisEventos />
    case '/organizador/publicar':
      return <PublicarEvento />
    case '/mi-cuenta/eliminar':
      return <EliminarCuenta />
    case '/terminos':
      return <Terminos />
    case '/privacidad':
      return <Privacidad />
    case '/normas':
      return <Normas />
    case '/cuenta-eliminada':
      return (
        <section>
          <h1>Tu cuenta se eliminó</h1>
          <p>Borramos tu cuenta y tus datos. Gracias por haber usado PLAN.</p>
          <Enlace a="/">Ir al inicio</Enlace>
        </section>
      )
    default: {
      // Direcciones con un dato variable, como la ficha de un evento (/eventos/12) o su edición
      const ficha = ruta.match(/^\/eventos\/(\d+)$/)
      if (ficha) return <FichaDeEvento id={ficha[1]} />
      const edicion = ruta.match(/^\/organizador\/eventos\/(\d+)\/editar$/)
      if (edicion) return <EditarEvento id={edicion[1]} />
      return (
        <section>
          <h1>No encontramos esta página</h1>
          <Enlace a="/">Ir al inicio</Enlace>
        </section>
      )
    }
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

// RNF-14: los textos legales quedan a mano desde cualquier pantalla
function Pie() {
  return (
    <footer className="pie">
      <Enlace a="/terminos">Términos de uso</Enlace>
      <Enlace a="/privacidad">Privacidad</Enlace>
      <Enlace a="/normas">Normas de publicación</Enlace>
    </footer>
  )
}
