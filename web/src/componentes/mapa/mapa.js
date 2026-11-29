import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import iconoUrl from 'leaflet/dist/images/marker-icon.png'
import iconoRetinaUrl from 'leaflet/dist/images/marker-icon-2x.png'
import sombraUrl from 'leaflet/dist/images/marker-shadow.png'

// Configuración común de los mapas: el centro de Uruguay, las teselas de OpenStreetMap y el ícono del marcador.

export const CENTRO_DE_URUGUAY = [-32.6, -55.9]
export const ZOOM_PAIS = 7
export const ZOOM_CALLE = 16

// El ícono se arma con las imágenes que trae Leaflet. Si no, Vite cambia sus rutas al empaquetar y el marcador
// aparece como una imagen rota.
export const icono = L.icon({
  iconUrl: iconoUrl,
  iconRetinaUrl: iconoRetinaUrl,
  shadowUrl: sombraUrl,
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  shadowSize: [41, 41],
})

// Crea un mapa dentro de un elemento de la página. OpenStreetMap exige mostrar la atribución.
export function crearMapa(elemento, centro, zoom) {
  const mapa = L.map(elemento).setView(centro, zoom)
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',
  }).addTo(mapa)
  return mapa
}

// La base guarda latitud y longitud con 6 decimales (DECIMAL(9,6)), unos 10 cm de precisión
export function redondear(coordenada) {
  return Math.round(coordenada * 1e6) / 1e6
}
