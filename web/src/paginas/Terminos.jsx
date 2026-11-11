import CorreoDeContacto from '../componentes/CorreoDeContacto.jsx'
import Enlace from '../componentes/Enlace.jsx'

// RNF-14: términos de uso. Se aceptan al registrarse (RF-04).
export default function Terminos() {
  return (
    <article className="documento">
      <h1>Términos de uso</h1>
      <p className="suave">Última actualización: 11 de noviembre de 2026</p>

      <h2>1. Qué es PLAN</h2>
      <p>
        PLAN es una plataforma web para descubrir y difundir eventos y actividades en Uruguay. Cualquier persona puede
        consultar los eventos sin crear una cuenta. Con una cuenta, además, puede marcar &quot;me gusta&quot;, agendar
        eventos, seguir a organizadores, recibir avisos y reportar contenido. Quien activa su perfil de organizador puede
        publicar eventos.
      </p>
      <p>
        PLAN no organiza los eventos que se publican ni vende entradas. Cada organizador es responsable de la
        información de sus eventos y de su realización: fechas, lugar, precio, cambios y cancelaciones.
      </p>

      <h2>2. Tu cuenta</h2>
      <ul>
        <li>Para crear una cuenta tenés que dar un nombre, un correo y una contraseña, y aceptar estos términos y la política de privacidad.</li>
        <li>Sos responsable de cuidar tu contraseña y de lo que se haga con tu cuenta.</li>
        <li>Podés eliminar tu cuenta cuando quieras desde &quot;Mi cuenta&quot;. Se borran tus datos personales, como explica la política de privacidad.</li>
      </ul>

      <h2>3. Uso de la plataforma</h2>
      <p>Al usar PLAN te comprometés a no:</p>
      <ul>
        <li>publicar información falsa o engañosa;</li>
        <li>usar la plataforma para molestar, discriminar o perjudicar a otras personas;</li>
        <li>reportar eventos sin motivo o de forma repetida para perjudicar a un organizador;</li>
        <li>intentar acceder a cuentas ajenas o interferir con el funcionamiento de la plataforma.</li>
      </ul>

      <h2>4. Organizadores y publicación de eventos</h2>
      <p>
        Para publicar eventos tenés que activar tu perfil de organizador y aceptar las{' '}
        <Enlace a="/normas">normas de publicación</Enlace>. El nombre público y el número de WhatsApp de tu perfil se
        muestran en tus eventos para que las personas interesadas puedan contactarte.
      </p>
      <p>Los eventos se publican de inmediato, sin revisión previa. Por eso cada organizador responde por lo que publica.</p>

      <h2>5. Reportes y moderación</h2>
      <p>
        Cualquier persona con cuenta puede reportar un evento. La administración revisa los reportes y puede ocultar o
        eliminar los eventos que no cumplan las normas de publicación, indicando el motivo al organizador. Ante
        incumplimientos graves o repetidos, puede suspender la cuenta. Mientras dure la suspensión, la cuenta no puede
        iniciar sesión y sus eventos no se muestran.
      </p>

      <h2>6. Eventos destacados</h2>
      <p>
        Los organizadores pueden pagar para destacar un evento durante 3, 7 o 30 días. El pago se hace a través de
        Mercado Pago y el destacado se activa solo cuando Mercado Pago confirma el pago. PLAN no recibe ni guarda los
        datos de tu tarjeta.
      </p>
      <p>
        Si el evento destacado se elimina, ya sea por decisión del organizador, porque elimina su cuenta o porque
        incumple las normas de publicación, el destacado termina en ese momento y no se reintegra el importe.
      </p>
      <p>Mientras PLAN funcione como proyecto académico, los pagos se hacen en el modo de prueba de Mercado Pago, sin dinero real.</p>

      <h2>7. Responsabilidad</h2>
      <p>
        PLAN hace lo posible para que la plataforma funcione correctamente, pero no garantiza que esté disponible sin
        interrupciones ni que la información publicada por los organizadores sea exacta. PLAN no responde por los eventos
        en sí ni por los acuerdos entre organizadores y asistentes.
      </p>

      <h2>8. Cambios en estos términos</h2>
      <p>
        Si estos términos cambian, se publica la nueva versión en esta página con su fecha de actualización. Seguir
        usando la plataforma después de un cambio implica aceptarlo.
      </p>

      <h2>9. Ley aplicable y contacto</h2>
      <p>
        Estos términos se rigen por las leyes de la República Oriental del Uruguay. Por cualquier consulta, escribinos a{' '}
        <CorreoDeContacto />.
      </p>
    </article>
  )
}
