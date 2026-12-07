import Enlace from './Enlace.jsx'

const SECCIONES = [
  { clave: 'eventos', texto: 'Mis eventos', a: '/organizador/eventos' },
  { clave: 'publicar', texto: 'Publicar evento', a: '/organizador/publicar' },
  { clave: 'perfil', texto: 'Perfil público', a: '/mi-cuenta/organizador' },
]

// Marco de las pantallas del organizador, con la barra lateral del mockup del panel.
// "Destacados" se agrega con CU-25.
export default function PanelDelOrganizador({ activo, children }) {
  return (
    <div className="panel-organizador">
      <nav className="barra-lateral" aria-label="Panel del organizador">
        <span className="suave">Panel del organizador</span>
        {SECCIONES.map((seccion) => (
          <Enlace
            key={seccion.clave}
            a={seccion.a}
            className={seccion.clave === activo ? 'actual' : undefined}
            aria-current={seccion.clave === activo ? 'page' : undefined}
          >
            {seccion.texto}
          </Enlace>
        ))}
      </nav>
      <div className="contenido-panel">{children}</div>
    </div>
  )
}
