import L from 'leaflet'
import { useEffect, useRef } from 'react'
import { CENTRO_DE_URUGUAY, ZOOM_CALLE, ZOOM_PAIS, crearMapa, icono, redondear } from './mapa.js'

// Permite marcar dónde es un evento, como al publicarlo (RF-55): un toque en el mapa pone el marcador y después
// se puede arrastrar para ajustarlo. Cada cambio se informa con alCambiar({ latitud, longitud }).
export default function SelectorDeUbicacion({ ubicacion, alCambiar }) {
  const contenedor = useRef(null)
  const marcador = useRef(null)
  // Se guarda la última función recibida para usarla dentro de los eventos de Leaflet sin recrear el mapa
  const avisar = useRef(alCambiar)
  avisar.current = alCambiar

  useEffect(() => {
    const centro = ubicacion ? [ubicacion.latitud, ubicacion.longitud] : CENTRO_DE_URUGUAY
    const mapa = crearMapa(contenedor.current, centro, ubicacion ? ZOOM_CALLE : ZOOM_PAIS)

    const informar = (posicion) => avisar.current({ latitud: redondear(posicion.lat), longitud: redondear(posicion.lng) })

    const ponerMarcador = (posicion) => {
      if (marcador.current) {
        marcador.current.setLatLng(posicion)
      } else {
        marcador.current = L.marker(posicion, { icon: icono, draggable: true }).addTo(mapa)
        marcador.current.on('dragend', () => informar(marcador.current.getLatLng()))
      }
      informar(posicion)
    }

    if (ubicacion) ponerMarcador(L.latLng(centro))
    mapa.on('click', (evento) => ponerMarcador(evento.latlng))

    return () => {
      mapa.remove()
      marcador.current = null
    }
    // El mapa se crea una sola vez; los cambios de ubicación los hace el propio mapa
  }, [])

  return (
    <div ref={contenedor} className="mapa" role="application" aria-label="Mapa para marcar la ubicación del evento" />
  )
}
