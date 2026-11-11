import CorreoDeContacto from '../componentes/CorreoDeContacto.jsx'

// RNF-14 y RNF-13: política de privacidad según la Ley N.º 18.331 de protección de datos personales
export default function Privacidad() {
  return (
    <article className="documento">
      <h1>Política de privacidad</h1>
      <p className="suave">Última actualización: 11 de noviembre de 2026</p>
      <p>
        Esta política explica qué datos personales recolecta PLAN, para qué los usa y cómo podés ejercer tus derechos, de
        acuerdo con la Ley N.º 18.331 de protección de datos personales.
      </p>

      <h2>1. Qué datos recolectamos</h2>
      <p>Solo pedimos los datos necesarios para que la plataforma funcione:</p>
      <ul>
        <li>Al crear una cuenta: tu nombre, tu correo y tu contraseña. La contraseña se guarda cifrada, de forma que nadie, ni siquiera la administración, puede leerla.</li>
        <li>Si lo agregás a tu perfil: una foto y tu departamento de referencia.</li>
        <li>
          Si activás el perfil de organizador: tu nombre público, una descripción, una foto y tu número de WhatsApp. Estos
          datos son públicos, porque se muestran en tus eventos.
        </li>
        <li>Lo que hacés en la plataforma: los eventos que marcás con &quot;me gusta&quot;, los que agendás, los organizadores que seguís, los reportes que enviás y las notificaciones que recibís.</li>
        <li>Si sos organizador: la cantidad de visitas y de contactos por WhatsApp de cada evento, sin identificar a las personas, y el historial de tus destacados.</li>
      </ul>

      <h2>2. Para qué los usamos</h2>
      <ul>
        <li>Para identificarte cuando iniciás sesión y mostrarte tu información.</li>
        <li>Para mostrar tus eventos y permitir que te contacten, si sos organizador.</li>
        <li>Para enviarte los avisos de la plataforma, como los recordatorios de los eventos que agendaste.</li>
        <li>Para moderar el contenido a partir de los reportes.</li>
      </ul>
      <p>No vendemos ni cedemos tus datos a terceros, ni los usamos con fines publicitarios.</p>

      <h2>3. Servicios de terceros</h2>
      <ul>
        <li>Los pagos de los destacados se procesan en Mercado Pago. PLAN no recibe ni guarda los datos de tu tarjeta.</li>
        <li>Los mapas se cargan desde OpenStreetMap directamente en tu navegador.</li>
        <li>Al tocar el contacto de un organizador, se abre WhatsApp, que tiene su propia política de privacidad.</li>
        <li>La plataforma y sus datos se alojan en servidores de Amazon Web Services.</li>
      </ul>

      <h2>4. Qué se guarda en tu navegador</h2>
      <p>
        Al iniciar sesión, tu navegador guarda un código de sesión para que no tengas que ingresar cada vez. Se borra al
        cerrar la sesión y deja de valer tras siete días sin usar la plataforma. No usamos cookies de publicidad ni de
        seguimiento.
      </p>

      <h2>5. Cuánto tiempo guardamos tus datos</h2>
      <p>
        Guardamos tus datos mientras tengas una cuenta. Si la eliminás, se borran tus datos personales, tus interacciones
        y, si sos organizador, tu perfil y tus eventos. Solo se conserva el registro de los pagos de destacados, sin
        ningún dato que te identifique, porque forma parte del historial de ingresos de la plataforma.
      </p>

      <h2>6. Tus derechos</h2>
      <p>
        Tenés derecho a acceder a tus datos, a corregirlos, a actualizarlos y a pedir que se eliminen. Podés ver tus datos
        y eliminar tu cuenta en cualquier momento desde &quot;Mi cuenta&quot;. Para cualquier otro pedido, escribinos a{' '}
        <CorreoDeContacto />. También podés presentar un reclamo ante la Unidad Reguladora y de Control de Datos
        Personales (URCDP).
      </p>

      <h2>7. Seguridad</h2>
      <p>
        Las contraseñas se guardan cifradas, la comunicación con la plataforma está protegida y cada operación verifica
        que quien la pide tenga permiso para hacerla.
      </p>

      <h2>8. Cambios en esta política</h2>
      <p>Si esta política cambia, se publica la nueva versión en esta página con su fecha de actualización.</p>
    </article>
  )
}
