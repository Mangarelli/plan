import L from 'leaflet'
import { useEffect, useRef } from 'react'
import { ZOOM_CALLE, crearMapa, icono } from './mapa.js'

// Muestra dónde es un evento, como en la ficha (RF-23). Solo lectura.
export default function MapaDeUbicacion({ latitud, longitud, titulo }) {
  const contenedor = useRef(null)

  useEffect(() => {
    // Leaflet maneja el mapa por su cuenta: React solo le presta el elemento. Al desmontar el componente se
    // elimina el mapa; en desarrollo React monta dos veces cada componente y, sin esto, el segundo falla.
    const mapa = crearMapa(contenedor.current, [latitud, longitud], ZOOM_CALLE)
    L.marker([latitud, longitud], { icon: icono }).addTo(mapa).bindPopup(titulo)
    return () => mapa.remove()
  }, [latitud, longitud, titulo])

  return <div ref={contenedor} className="mapa" role="region" aria-label={`Mapa con la ubicación de ${titulo}`} />
}
