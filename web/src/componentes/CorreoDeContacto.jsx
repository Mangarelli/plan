// Correo al que se escribe por consultas sobre la cuenta y los datos personales. Se define antes de la puesta en
// marcha; mientras tanto, los textos legales muestran que está pendiente.
const CORREO_CONTACTO = ''

export default function CorreoDeContacto() {
  if (!CORREO_CONTACTO) return <strong>[correo de contacto pendiente]</strong>
  return <a href={`mailto:${CORREO_CONTACTO}`}>{CORREO_CONTACTO}</a>
}
