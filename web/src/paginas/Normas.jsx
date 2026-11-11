import Enlace from '../componentes/Enlace.jsx'

// RNF-14: normas de publicación. Los organizadores las aceptan al activar su perfil (RF-49).
export default function Normas() {
  return (
    <article className="documento">
      <h1>Normas de publicación</h1>
      <p className="suave">Última actualización: 11 de noviembre de 2026</p>
      <p>
        Los eventos se publican de inmediato, sin revisión previa. Estas normas cuidan que lo que se publica en PLAN sea
        útil y confiable para todos. Al activar tu perfil de organizador te comprometés a cumplirlas.
      </p>

      <h2>Qué se puede publicar</h2>
      <ul>
        <li>Eventos y actividades reales que se hagan en Uruguay: espectáculos, ferias, talleres, encuentros deportivos y otras actividades abiertas al público.</li>
        <li>Eventos gratuitos o pagos.</li>
      </ul>

      <h2>Cómo publicar</h2>
      <ul>
        <li>Indicá la fecha, el horario, el lugar y el precio correctos, y actualizalos si cambian.</li>
        <li>Elegí la categoría que mejor describa el evento.</li>
        <li>Usá imágenes propias o que tengas permiso para usar.</li>
        <li>Si el evento se suspende, inactivalo o eliminalo para que nadie vaya en vano.</li>
        <li>Publicá cada evento una sola vez.</li>
      </ul>

      <h2>Qué no se puede publicar</h2>
      <ul>
        <li>Eventos falsos o con información engañosa.</li>
        <li>Contenido ofensivo, violento, discriminatorio o sexual explícito.</li>
        <li>Actividades ilegales o la venta de productos o servicios prohibidos.</li>
        <li>Publicidad que no corresponda a un evento.</li>
        <li>Datos personales de otras personas sin su consentimiento.</li>
      </ul>

      <h2>Qué pasa si no se cumplen</h2>
      <p>
        Cualquier persona con cuenta puede reportar un evento. La administración revisa los reportes y, si el evento no
        cumple estas normas, puede ocultarlo o eliminarlo, y te avisa el motivo. Si los incumplimientos son graves o se
        repiten, puede suspender tu cuenta. Más detalles en los <Enlace a="/terminos">términos de uso</Enlace>.
      </p>
    </article>
  )
}
