import { useState } from 'react'
import MapaDeUbicacion from './MapaDeUbicacion.jsx'
import SelectorDeUbicacion from './SelectorDeUbicacion.jsx'

// Las dos formas en que PLAN usa el mapa: marcar la ubicación al publicar un evento y mostrarla en la ficha
export default function App() {
  const [ubicacion, setUbicacion] = useState(null)

  return (
    <main>
      <h1>Prueba de concepto: mapas con Leaflet</h1>

      <section>
        <h2>1. Marcar la ubicación al publicar (RF-55)</h2>
        <p>Tocá el mapa para poner el marcador. Después podés arrastrarlo para ajustar el lugar.</p>
        <SelectorDeUbicacion ubicacion={ubicacion} alCambiar={setUbicacion} />
        <p>
          {ubicacion
            ? `Latitud ${ubicacion.latitud}, longitud ${ubicacion.longitud}`
            : 'Todavía no marcaste ninguna ubicación.'}
        </p>
      </section>

      <section>
        <h2>2. Mostrar la ubicación en la ficha (RF-23)</h2>
        {ubicacion ? (
          // La key hace que el mapa se vuelva a crear cuando cambia la ubicación marcada
          <MapaDeUbicacion
            key={`${ubicacion.latitud},${ubicacion.longitud}`}
            latitud={ubicacion.latitud}
            longitud={ubicacion.longitud}
            titulo="Evento de prueba"
          />
        ) : (
          <p>Marcá una ubicación arriba para verla como en la ficha del evento.</p>
        )}
      </section>
    </main>
  )
}
