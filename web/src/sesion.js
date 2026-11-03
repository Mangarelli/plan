import { createContext, useContext } from 'react'

// Sesión del usuario en la aplicación web. El token se guarda en el navegador; al recargar la página se
// consultan los datos de la cuenta para saber quién inició sesión y con qué roles.

export const SesionContext = createContext(null)

export function useSesion() {
  return useContext(SesionContext)
}

// RF-12: las pantallas y acciones que requieren cuenta piden iniciar sesión y, al ingresar, se vuelve a ellas
export function rutaParaIngresar(volver = window.location.pathname + window.location.search) {
  return `/ingresar?volver=${encodeURIComponent(volver)}`
}
