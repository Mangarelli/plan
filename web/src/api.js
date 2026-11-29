// Acceso a la API del servidor. Agrega el token de sesión a cada solicitud, guarda el token renovado que envía el
// servidor mientras hay actividad (RNF-11) y convierte las respuestas de error en un ErrorDeApi con el mensaje
// para mostrar y, si corresponde, el mensaje de cada campo.

const CLAVE_TOKEN = 'plan.token'
const ENCABEZADO_RENOVADO = 'X-Token-Renovado'

let alVencerLaSesion = () => {}

export class ErrorDeApi extends Error {
  constructor(estado, mensaje, campos = {}) {
    super(mensaje)
    this.estado = estado
    this.campos = campos
  }
}

// El almacenamiento local puede no estar disponible (por ejemplo, en navegación privada estricta)
export function tokenGuardado() {
  try {
    return localStorage.getItem(CLAVE_TOKEN)
  } catch {
    return null
  }
}

export function guardarToken(token) {
  try {
    if (token) localStorage.setItem(CLAVE_TOKEN, token)
    else localStorage.removeItem(CLAVE_TOKEN)
  } catch {
    // Sin almacenamiento, la sesión dura mientras la página siga abierta
  }
}

export function cuandoVenzaLaSesion(accion) {
  alVencerLaSesion = accion
}

// publica: no envía el token, para que un token vencido no impida registrarse o iniciar sesión.
// datos: un objeto, que se envía como JSON, o un FormData, para enviar archivos como las imágenes.
export async function pedir(ruta, { metodo = 'GET', datos, publica = false } = {}) {
  const token = publica ? null : tokenGuardado()
  const conArchivos = datos instanceof FormData
  const encabezados = {}
  // Con archivos, el navegador arma el encabezado multipart por su cuenta
  if (datos !== undefined && !conArchivos) encabezados['Content-Type'] = 'application/json'
  if (token) encabezados.Authorization = `Bearer ${token}`

  let respuesta
  try {
    respuesta = await fetch(ruta, {
      method: metodo,
      headers: encabezados,
      body: datos === undefined || conArchivos ? datos : JSON.stringify(datos),
    })
  } catch {
    throw new ErrorDeApi(0, 'No se pudo conectar con el servidor. Revisá tu conexión e intentá de nuevo.')
  }

  const renovado = respuesta.headers.get(ENCABEZADO_RENOVADO)
  if (renovado) guardarToken(renovado)

  const cuerpo = await respuesta.json().catch(() => null)
  if (!respuesta.ok) {
    // Con un token vencido o de una cuenta suspendida, la sesión se da por cerrada
    if (respuesta.status === 401 && token) {
      guardarToken(null)
      alVencerLaSesion()
    }
    throw new ErrorDeApi(respuesta.status, cuerpo?.mensaje ?? 'Ocurrió un error. Intentá de nuevo.', cuerpo?.campos)
  }
  return cuerpo
}
