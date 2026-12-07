import L from 'leaflet'
import { useEffect, useRef } from 'react'
import { ZOOM_CALLE, crearMapa, icono } from './mapa.js'

// Muestra dónde es un evento, en su ficha (RF-23). Solo lectura.
// Viene de la prueba de concepto de la capacitación (capacitacion/poc-leaflet).
export default function MapaDeUbicacion({ latitud, longitud, titulo }) {
  const contenedor = useRef(null)

  useEffect(() => {
    // Leaflet maneja el mapa por su cuenta: React solo le presta el elemento y lo elimina al desmontarse
    const mapa = crearMapa(contenedor.current, [latitud, longitud], ZOOM_CALLE)
    L.marker([latitud, longitud], { icon: icono }).addTo(mapa).bindPopup(titulo)
    return () => mapa.remove()
  }, [latitud, longitud, titulo])

  return (
    <div className="mapa">
      <div ref={contenedor} className="lienzo" role="region" aria-label={`Mapa con la ubicación de ${titulo}`} />
    </div>
  )
}
