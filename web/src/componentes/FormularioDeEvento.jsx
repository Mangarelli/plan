import { useEffect, useState } from 'react'
import { pedir } from '../api.js'
import Campo from './Campo.jsx'
import Enlace from './Enlace.jsx'
import ImagenesDelEvento from './ImagenesDelEvento.jsx'
import SelectorDeUbicacion from './mapa/SelectorDeUbicacion.jsx'

const VACIOS = {
  titulo: '',
  categoriaId: '',
  fechaInicio: '',
  fechaFin: '',
  gratuito: true,
  precio: '',
  departamentoId: '',
  direccion: '',
  descripcion: '',
}

// Los datos de un evento ya publicado, como los usan los campos. Las fechas van sin los segundos.
function datosDe(evento) {
  return {
    titulo: evento.titulo,
    categoriaId: evento.categoriaId,
    fechaInicio: evento.fechaInicio.slice(0, 16),
    fechaFin: evento.fechaFin?.slice(0, 16) ?? '',
    gratuito: evento.gratuito,
    precio: evento.gratuito ? '' : evento.precio,
    departamentoId: evento.departamentoId,
    direccion: evento.direccion ?? '',
    descripcion: evento.descripcion ?? '',
  }
}

// Formulario del mockup, con los datos a la izquierda y el mapa a la derecha. Lo usan publicar (CU-19), que empieza
// vacío, y editar (CU-21), que recibe el evento. alGuardar envía los datos al servidor; si falla, el formulario
// muestra el error de cada campo.
export default function FormularioDeEvento({ titulo, boton, botonEnviando, evento = null, alGuardar }) {
  const [categorias, setCategorias] = useState([])
  const [departamentos, setDepartamentos] = useState([])
  const [datos, setDatos] = useState(evento ? datosDe(evento) : VACIOS)
  const [ubicacion, setUbicacion] = useState(evento && { latitud: evento.latitud, longitud: evento.longitud })
  const [enlaces, setEnlaces] = useState(
    (evento?.enlaces ?? []).map((enlace) => ({ url: enlace.url, descripcion: enlace.descripcion ?? '' })),
  )
  // Cada imagen es un archivo recién elegido o la dirección de una que el evento ya tenía
  const [portada, setPortada] = useState(evento?.portada ?? null)
  const [galeria, setGaleria] = useState(evento?.galeria ?? [])
  const [errores, setErrores] = useState({})
  const [mensaje, setMensaje] = useState('')
  const [enviando, setEnviando] = useState(false)

  useEffect(() => {
    pedir('/api/categorias', { publica: true }).then(setCategorias)
    pedir('/api/departamentos', { publica: true }).then(setDepartamentos)
  }, [])

  const cambiar = (e) => {
    const { name, value } = e.target
    setDatos({ ...datos, [name]: value })
    setErrores({ ...errores, [name]: undefined })
  }

  const cambiarUbicacion = (nueva) => {
    setUbicacion(nueva)
    setErrores({ ...errores, latitud: undefined, longitud: undefined, ubicacion: undefined })
  }

  const cambiarEnlace = (indice, campo, valor) => {
    setEnlaces(enlaces.map((enlace, i) => (i === indice ? { ...enlace, [campo]: valor } : enlace)))
    setErrores({ ...errores, enlaces: undefined })
  }

  const cambiarPortada = (archivo) => {
    setPortada(archivo)
    setErrores({ ...errores, portada: undefined })
  }

  const cambiarGaleria = (archivos) => {
    setGaleria(archivos)
    setErrores({ ...errores, galeria: undefined })
  }

  const errorDeImagenes = (campo, texto) => setErrores({ ...errores, [campo]: texto })

  const enviar = async (e) => {
    e.preventDefault()
    setEnviando(true)
    setMensaje('')
    // Los datos van como JSON en la parte "datos" y las imágenes como archivos, en una sola solicitud: si algo
    // falla, no se guarda nada (ER2)
    const datosDelEvento = {
      titulo: datos.titulo,
      descripcion: datos.descripcion,
      categoriaId: datos.categoriaId || null,
      departamentoId: datos.departamentoId || null,
      fechaInicio: datos.fechaInicio || null,
      fechaFin: datos.fechaFin || null,
      // Sin precio, el evento es gratuito
      precio: datos.gratuito ? null : datos.precio || null,
      direccion: datos.direccion,
      latitud: ubicacion?.latitud ?? null,
      longitud: ubicacion?.longitud ?? null,
      enlaces: enlaces.filter((enlace) => enlace.url.trim() !== ''),
    }
    const envio = new FormData()
    envio.append('datos', new Blob([JSON.stringify(datosDelEvento)], { type: 'application/json' }))
    if (portada instanceof File) envio.append('portada', portada)
    for (const imagen of galeria) {
      if (imagen instanceof File) envio.append('galeria', imagen)
    }
    if (evento) {
      // Al editar se informa qué imágenes de las que ya tenía se conservan; el servidor borra las demás
      const conservadas = [portada, ...galeria].filter((imagen) => typeof imagen === 'string')
      envio.append('conservadas', new Blob([JSON.stringify(conservadas)], { type: 'application/json' }))
    }
    try {
      // Si se guardó, la página muestra otra cosa y este formulario deja de estar en pantalla
      await alGuardar(envio)
    } catch (error) {
      setErrores(error.campos ?? {})
      setMensaje(error.message)
      setEnviando(false)
    }
  }

  const errorDeUbicacion = errores.latitud || errores.longitud || errores.ubicacion
  // Los errores de un enlace llegan como enlaces o como enlaces[0].url
  const errorDeEnlaces = Object.entries(errores).find(([campo, texto]) => campo.startsWith('enlaces') && texto)?.[1]

  return (
    <section className="formulario">
      <h1>{titulo}</h1>
      <form onSubmit={enviar} noValidate className="dos-columnas">
        <div className="columna">
          <Campo etiqueta="Título *" name="titulo" value={datos.titulo} onChange={cambiar} error={errores.titulo} />
          <Campo
            etiqueta="Categoría *"
            name="categoriaId"
            opciones={categorias}
            value={datos.categoriaId}
            onChange={cambiar}
            error={errores.categoriaId}
          />
          <div className="fila">
            <Campo
              etiqueta="Inicio *"
              name="fechaInicio"
              type="datetime-local"
              value={datos.fechaInicio}
              onChange={cambiar}
              error={errores.fechaInicio}
            />
            <Campo
              etiqueta="Fin"
              name="fechaFin"
              type="datetime-local"
              value={datos.fechaFin}
              onChange={cambiar}
              error={errores.fechaFin}
            />
          </div>
          <fieldset className="campo">
            <legend>Precio</legend>
            <div className="opciones-precio">
              <label className="casilla">
                <input type="radio" name="gratuito" checked={datos.gratuito} onChange={() => setDatos({ ...datos, gratuito: true })} />
                <span>Gratis</span>
              </label>
              <label className="casilla">
                <input type="radio" name="gratuito" checked={!datos.gratuito} onChange={() => setDatos({ ...datos, gratuito: false })} />
                <span>Pago</span>
              </label>
            </div>
            {!datos.gratuito && (
              <Campo
                etiqueta="Precio en pesos"
                name="precio"
                type="number"
                min="0"
                step="any"
                value={datos.precio}
                onChange={cambiar}
                error={errores.precio}
              />
            )}
          </fieldset>
          <div className="fila">
            <Campo
              etiqueta="Departamento *"
              name="departamentoId"
              opciones={departamentos}
              value={datos.departamentoId}
              onChange={cambiar}
              error={errores.departamentoId}
            />
            <Campo
              etiqueta="Dirección"
              name="direccion"
              value={datos.direccion}
              onChange={cambiar}
              ayuda="Por ejemplo, el nombre del lugar o la calle."
              error={errores.direccion}
            />
          </div>
          <Campo
            etiqueta="Descripción"
            name="descripcion"
            multilinea
            rows={5}
            value={datos.descripcion}
            onChange={cambiar}
            error={errores.descripcion}
          />
          <fieldset className="campo">
            <legend>Enlaces externos</legend>
            {enlaces.map((enlace, indice) => (
              <div className="enlace-externo" key={indice}>
                <input
                  aria-label={`Dirección del enlace ${indice + 1}`}
                  placeholder="https://entradas…"
                  value={enlace.url}
                  onChange={(e) => cambiarEnlace(indice, 'url', e.target.value)}
                />
                <input
                  aria-label={`Descripción del enlace ${indice + 1}`}
                  placeholder="Por ejemplo, Comprar entradas"
                  value={enlace.descripcion}
                  onChange={(e) => cambiarEnlace(indice, 'descripcion', e.target.value)}
                />
                <button type="button" className="enlace" onClick={() => setEnlaces(enlaces.filter((_, i) => i !== indice))}>
                  Quitar
                </button>
              </div>
            ))}
            <button type="button" className="enlace" onClick={() => setEnlaces([...enlaces, { url: '', descripcion: '' }])}>
              + Agregar enlace
            </button>
            {errorDeEnlaces && <small className="error">{errorDeEnlaces}</small>}
          </fieldset>
        </div>

        <div className="columna">
          <div className="campo">
            <span className="etiqueta">Ubicación en el mapa *</span>
            <SelectorDeUbicacion ubicacion={ubicacion} alCambiar={cambiarUbicacion} invalido={Boolean(errorDeUbicacion)} />
            {errorDeUbicacion ? (
              <small className="error">{errorDeUbicacion}</small>
            ) : (
              <small className="suave">Tocá el mapa para marcar el lugar. Podés arrastrar el marcador para ajustarlo.</small>
            )}
          </div>
          <ImagenesDelEvento
            portada={portada}
            galeria={galeria}
            alCambiarPortada={cambiarPortada}
            alCambiarGaleria={cambiarGaleria}
            errores={errores}
            alError={errorDeImagenes}
          />
        </div>

        <div className="pie-de-formulario">
          <small className="suave">* Campos obligatorios</small>
          {mensaje && (
            <p className="error" role="alert">
              {mensaje}
            </p>
          )}
          <div className="acciones">
            <Enlace a="/organizador/eventos" className="boton secundario">
              Cancelar
            </Enlace>
            <button type="submit" className="boton" disabled={enviando}>
              {enviando ? botonEnviando : boton}
            </button>
          </div>
        </div>
      </form>
    </section>
  )
}
