import { useEffect, useState } from 'react'
import { pedir } from '../api.js'
import Campo from '../componentes/Campo.jsx'
import Enlace from '../componentes/Enlace.jsx'
import ImagenesDelEvento from '../componentes/ImagenesDelEvento.jsx'
import PanelDelOrganizador from '../componentes/PanelDelOrganizador.jsx'
import RequiereSesion from '../componentes/RequiereSesion.jsx'
import SelectorDeUbicacion from '../componentes/mapa/SelectorDeUbicacion.jsx'
import { useSesion } from '../sesion.js'

// CU-19 Publicar un evento: el formulario del mockup, con los datos a la izquierda y el mapa a la derecha.
// Las reglas (datos obligatorios, fechas, ubicación) las valida el servidor, que devuelve el error de cada campo.
export default function PublicarEvento() {
  return (
    <RequiereSesion motivo="Para publicar eventos tenés que iniciar sesión.">
      <SoloOrganizadores />
    </RequiereSesion>
  )
}

function SoloOrganizadores() {
  const { usuario } = useSesion()
  if (usuario.roles.includes('ORGANIZADOR')) {
    return (
      <PanelDelOrganizador activo="publicar">
        <FormularioDeEvento />
      </PanelDelOrganizador>
    )
  }
  return (
    <section className="aviso">
      <h1>Activá tu perfil de organizador</h1>
      <p>Para publicar eventos primero tenés que activar tu perfil de organizador.</p>
      <Enlace a="/mi-cuenta/organizador" className="boton">
        Activar perfil de organizador
      </Enlace>
    </section>
  )
}

const VACIO = {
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

function FormularioDeEvento() {
  const [categorias, setCategorias] = useState([])
  const [departamentos, setDepartamentos] = useState([])
  const [datos, setDatos] = useState(VACIO)
  const [ubicacion, setUbicacion] = useState(null)
  const [enlaces, setEnlaces] = useState([])
  const [portada, setPortada] = useState(null)
  const [galeria, setGaleria] = useState([])
  const [errores, setErrores] = useState({})
  const [mensaje, setMensaje] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [publicado, setPublicado] = useState(null)

  useEffect(() => {
    pedir('/api/categorias', { publica: true }).then(setCategorias)
    pedir('/api/departamentos', { publica: true }).then(setDepartamentos)
  }, [])

  const cambiar = (evento) => {
    const { name, value } = evento.target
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

  const publicar = async (evento) => {
    evento.preventDefault()
    setEnviando(true)
    setMensaje('')
    // Los datos van como JSON en la parte "datos" y las imágenes como archivos, en una sola solicitud: si algo
    // falla, el evento no se publica (ER2)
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
    if (portada) envio.append('portada', portada)
    for (const imagen of galeria) envio.append('galeria', imagen)
    try {
      const creado = await pedir('/api/organizador/eventos', { metodo: 'POST', datos: envio })
      setPublicado(creado)
    } catch (error) {
      setErrores(error.campos ?? {})
      setMensaje(error.message)
    }
    setEnviando(false)
  }

  const publicarOtro = () => {
    setPublicado(null)
    setDatos(VACIO)
    setUbicacion(null)
    setEnlaces([])
    setPortada(null)
    setGaleria([])
    setErrores({})
  }

  if (publicado) return <EventoPublicado evento={publicado} alPublicarOtro={publicarOtro} />

  const errorDeUbicacion = errores.latitud || errores.longitud || errores.ubicacion
  // Los errores de un enlace llegan como enlaces o como enlaces[0].url
  const errorDeEnlaces = Object.entries(errores).find(([campo, texto]) => campo.startsWith('enlaces') && texto)?.[1]

  return (
    <section className="formulario">
      <h1>Publicar evento</h1>
      <form onSubmit={publicar} noValidate className="dos-columnas">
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
              {enviando ? 'Publicando…' : 'Publicar evento'}
            </button>
          </div>
        </div>
      </form>
    </section>
  )
}

function EventoPublicado({ evento, alPublicarOtro }) {
  const fecha = new Date(evento.fechaInicio).toLocaleString('es-UY', { dateStyle: 'full', timeStyle: 'short', hourCycle: 'h23' })
  return (
    <section className="aviso">
      {evento.portada && <img className="portada-publicada" src={evento.portada} alt={`Portada de ${evento.titulo}`} />}
      <h1>Tu evento se publicó</h1>
      <p>
        <strong>{evento.titulo}</strong> ya está activo en {evento.departamento}, el {fecha}.
      </p>
      <div className="acciones">
        <Enlace a="/organizador/eventos" className="boton secundario">
          Ver mis eventos
        </Enlace>
        <button type="button" className="boton" onClick={alPublicarOtro}>
          Publicar otro evento
        </button>
      </div>
    </section>
  )
}
