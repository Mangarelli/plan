// Controles rápidos de las imágenes antes de enviarlas. El servidor vuelve a validarlas y las optimiza (RF-58).

export const MAXIMO_MB = 10
const TIPOS = ['image/jpeg', 'image/png']

// Devuelve el error para mostrar, o null si la imagen se puede enviar
export function errorDeImagen(archivo) {
  if (!TIPOS.includes(archivo.type)) return 'La imagen tiene que ser JPG o PNG'
  if (archivo.size > MAXIMO_MB * 1024 * 1024) return `Cada imagen puede pesar hasta ${MAXIMO_MB} MB`
  return null
}
