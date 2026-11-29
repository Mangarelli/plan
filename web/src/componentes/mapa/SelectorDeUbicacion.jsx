import L from 'leaflet'
import { useEffect, useRef } from 'react'
import { CENTRO_DE_URUGUAY, ZOOM_CALLE, ZOOM_PAIS, crearMapa, icono, redondear } from './mapa.js'

// Marcar dónde es un evento al publicarlo (RF-55): un toque en el mapa pone el marcador y después se puede
// arrastrar para ajustarlo. Cada cambio se informa con alCambiar({ latitud, longitud }).
// Viene de la prueba de concepto de la capacitación (capacitacion/poc-leaflet).
export default function SelectorDeUbicacion({ ubicacion, alCambiar, invalido = false }) {
  const contenedor = useRef(null)
  const marcador = useRef(null)
  // El mapa se crea una sola vez, con la ubicación inicial; después los cambios los hace el propio mapa
  const inicial = useRef(ubicacion)
  // Se guarda la última función recibida para usarla dentro de los eventos de Leaflet sin recrear el mapa
  const avisar = useRef(alCambiar)
  useEffect(() => {
    avisar.current = alCambiar
  })

  useEffect(() => {
    const desde = inicial.current
    const centro = desde ? [desde.latitud, desde.longitud] : CENTRO_DE_URUGUAY
    const mapa = crearMapa(contenedor.current, centro, desde ? ZOOM_CALLE : ZOOM_PAIS)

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

    if (desde) ponerMarcador(L.latLng(centro))
    mapa.on('click', (evento) => ponerMarcador(evento.latlng))

    return () => {
      mapa.remove()
      marcador.current = null
    }
  }, [])

  // Leaflet agrega sus propias clases al elemento del mapa: por eso React maneja solo el marco de afuera, y el de
  // adentro, donde dibuja Leaflet, no cambia nunca
  return (
    <div className={invalido ? 'mapa invalido' : 'mapa'}>
      <div ref={contenedor} className="lienzo" role="application" aria-label="Mapa para marcar la ubicación del evento" />
    </div>
  )
}
