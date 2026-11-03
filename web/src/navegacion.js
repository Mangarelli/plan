import { useEffect, useState } from 'react'

// Navegación entre pantallas sin recargar la página, con direcciones reales (/ingresar, /mi-cuenta...) para que
// funcionen los botones del navegador y se puedan compartir los enlaces.

function leerUbicacion() {
  return { ruta: window.location.pathname, parametros: new URLSearchParams(window.location.search) }
}

export function navegar(destino, { reemplazar = false } = {}) {
  if (reemplazar) window.history.replaceState(null, '', destino)
  else window.history.pushState(null, '', destino)
  window.dispatchEvent(new PopStateEvent('popstate'))
  window.scrollTo(0, 0)
}

export function useUbicacion() {
  const [ubicacion, setUbicacion] = useState(leerUbicacion)
  useEffect(() => {
    const actualizar = () => setUbicacion(leerUbicacion())
    window.addEventListener('popstate', actualizar)
    return () => window.removeEventListener('popstate', actualizar)
  }, [])
  return ubicacion
}

// Destino al que volver después de ingresar; solo se aceptan rutas de la propia aplicación
export function destinoSeguro(volver) {
  return volver && volver.startsWith('/') && !volver.startsWith('//') ? volver : '/'
}
