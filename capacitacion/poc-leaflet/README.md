# Prueba de concepto: mapas con Leaflet

Capacitación del Sprint 1 (issue #10). Es un proyecto aparte, sin servidor, para entender cómo se usa el mapa antes de
implementarlo en la publicación de eventos (CU-19, RF-55) y en la ficha (CU-03, RF-23).

## Qué es cada cosa

- **OpenStreetMap**: el mapa del mundo hecho por voluntarios, de uso libre. Entrega el mapa en "teselas", imágenes
  cuadradas de 256 píxeles que el navegador pide según la zona y el zoom. Exige mostrar la atribución
  "© OpenStreetMap" en el mapa.
- **Leaflet**: la biblioteca de JavaScript que arma el mapa con esas teselas, permite moverlo y hacer zoom, y dibuja
  los marcadores.

Los mapas se cargan directamente en el navegador, sin pasar por el servidor de PLAN, como prevé la arquitectura.

## Qué hace cada archivo

| Archivo | Qué muestra |
|---|---|
| `src/mapa.js` | Lo común: el centro de Uruguay, las teselas de OpenStreetMap, el ícono del marcador y el redondeo a 6 decimales |
| `src/SelectorDeUbicacion.jsx` | Marcar la ubicación al publicar: un toque pone el marcador y después se puede arrastrar |
| `src/MapaDeUbicacion.jsx` | Mostrar la ubicación en la ficha, solo lectura |
| `src/App.jsx` | Las dos cosas juntas: lo que se marca arriba se ve abajo como en la ficha |

## Probarla

```bash
npm install
npm run dev
```

Queda en http://localhost:5173. Tocá el mapa de arriba, arrastrá el marcador y mirá cómo cambian las coordenadas y el
mapa de abajo.

## Lo que se aprendió

- **React y Leaflet se reparten el trabajo.** React crea un `div` vacío y Leaflet dibuja el mapa adentro, en un
  `useEffect`. Al desmontar el componente hay que llamar a `mapa.remove()`; en desarrollo React monta los componentes
  dos veces y, sin eso, el segundo intento falla con "Map container is already initialized".
- **El contenedor necesita un alto.** Sin `height` en el CSS, el mapa no se ve.
- **El ícono del marcador** se arma con las imágenes que trae Leaflet (`L.icon`). Si se usa el ícono por defecto,
  Vite cambia las rutas de las imágenes al empaquetar y el marcador aparece roto.
- **Las coordenadas** se redondean a 6 decimales, unos 10 cm, porque la tabla `evento` guarda latitud y longitud
  como `DECIMAL(9,6)`.
- **Versión:** se usa Leaflet 1.9.4, la última estable. La 2.0 todavía está en beta.
- No hizo falta `react-leaflet`: con `useRef` y `useEffect` alcanza, y es una biblioteca menos.

## Qué cambia en el proyecto

- El selector va en el formulario de publicación (CU-19): la latitud y la longitud se envían al servidor junto con
  el resto de los datos del evento.
- El mapa de solo lectura va en la ficha del evento (CU-03).
- Las teselas de `tile.openstreetmap.org` alcanzan para el uso del proyecto. Su política de uso pide no hacer un uso
  intensivo; si la plataforma creciera mucho, habría que pasar a un proveedor de teselas.
