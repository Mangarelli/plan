import { useEffect, useState } from 'react'
import { errorDeImagen } from '../imagenes.js'

const MAXIMO_GALERIA = 4

// Portada (RF-56) y galería de hasta cuatro imágenes (RF-57), con una vista previa de cada una. Cada imagen es un
// archivo recién elegido o, al editar, la dirección de una que el evento ya tenía.
export default function ImagenesDelEvento({ portada, galeria, alCambiarPortada, alCambiarGaleria, errores, alError }) {
  const elegirPortada = (evento) => {
    const archivo = evento.target.files[0]
    evento.target.value = ''
    if (!archivo) return
    const error = errorDeImagen(archivo)
    if (error) return alError('portada', error)
    alCambiarPortada(archivo)
  }

  const agregarAGaleria = (evento) => {
    const archivos = [...evento.target.files]
    evento.target.value = ''
    for (const archivo of archivos) {
      const error = errorDeImagen(archivo)
      if (error) return alError('galeria', error)
    }
    if (galeria.length + archivos.length > MAXIMO_GALERIA) {
      return alError('galeria', `Podés cargar hasta ${MAXIMO_GALERIA} imágenes en la galería`)
    }
    alCambiarGaleria([...galeria, ...archivos])
  }

  return (
    <>
      <div className="campo">
        <span className="etiqueta">Imagen de portada</span>
        {portada ? (
          <div className="vista-previa portada">
            <Previa imagen={portada} texto="Imagen de portada" />
            <button type="button" className="enlace" onClick={() => alCambiarPortada(null)}>
              Quitar
            </button>
          </div>
        ) : (
          <label className="zona-de-carga">
            <input type="file" accept="image/jpeg,image/png" onChange={elegirPortada} />
            <span>Elegir una imagen</span>
          </label>
        )}
        {errores.portada ? (
          <small className="error">{errores.portada}</small>
        ) : (
          <small className="suave">JPG o PNG, hasta 10 MB.</small>
        )}
      </div>

      <div className="campo">
        <span className="etiqueta">Galería (hasta {MAXIMO_GALERIA} imágenes)</span>
        <div className="galeria">
          {galeria.map((imagen, indice) => (
            <div className="vista-previa" key={`${imagen.name ?? imagen}-${indice}`}>
              <Previa imagen={imagen} texto={`Imagen ${indice + 1} de la galería`} />
              <button type="button" className="enlace" onClick={() => alCambiarGaleria(galeria.filter((_, i) => i !== indice))}>
                Quitar
              </button>
            </div>
          ))}
          {galeria.length < MAXIMO_GALERIA && (
            <label className="zona-de-carga chica" aria-label="Agregar imágenes a la galería">
              <input type="file" accept="image/jpeg,image/png" multiple onChange={agregarAGaleria} />
              <span>+</span>
            </label>
          )}
        </div>
        {errores.galeria && <small className="error">{errores.galeria}</small>}
      </div>
    </>
  )
}

function Previa({ imagen, texto }) {
  return typeof imagen === 'string' ? <img src={imagen} alt={texto} /> : <PreviaDeArchivo archivo={imagen} texto={texto} />
}

// Muestra el archivo elegido antes de enviarlo, sin subirlo todavía
function PreviaDeArchivo({ archivo, texto }) {
  const [url, setUrl] = useState(null)
  // El navegador lee el archivo y avisa cuando terminó; si el componente se desmonta antes, se cancela
  useEffect(() => {
    const lector = new FileReader()
    lector.onload = () => setUrl(lector.result)
    lector.readAsDataURL(archivo)
    return () => lector.abort()
  }, [archivo])
  return url && <img src={url} alt={texto} />
}
