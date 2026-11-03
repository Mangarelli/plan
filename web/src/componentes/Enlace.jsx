import { navegar } from '../navegacion.js'

// Enlace interno: cambia de pantalla sin recargar la página
export default function Enlace({ a, children, ...resto }) {
  const alHacerClic = (evento) => {
    // Con Ctrl, Shift o la rueda del ratón, el navegador abre el enlace en otra pestaña como siempre
    if (evento.button !== 0 || evento.metaKey || evento.ctrlKey || evento.shiftKey || evento.altKey) return
    evento.preventDefault()
    navegar(a)
  }
  return (
    <a href={a} onClick={alHacerClic} {...resto}>
      {children}
    </a>
  )
}
