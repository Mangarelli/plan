import { useEffect, useState } from 'react'
import { pedir } from '../api.js'
import Campo from '../componentes/Campo.jsx'
import Enlace from '../componentes/Enlace.jsx'
import RequiereSesion from '../componentes/RequiereSesion.jsx'
import { errorDeImagen } from '../imagenes.js'
import { navegar } from '../navegacion.js'
import { useSesion } from '../sesion.js'

// CU-18: si el usuario todavía no es organizador, activa su perfil; si ya lo es, lo edita (RF-48 a RF-51)
export default function PerfilOrganizador() {
  return (
    <RequiereSesion motivo="Para publicar eventos tenés que iniciar sesión.">
      <FormularioDePerfil />
    </RequiereSesion>
  )
}

function FormularioDePerfil() {
  const { usuario } = useSesion()
  return usuario.roles.includes('ORGANIZADOR') ? <EdicionDePerfil /> : <ActivacionDePerfil />
}

// Estado y envío comunes a los dos formularios
function useFormulario(inicial) {
  const [datos, setDatos] = useState(inicial)
  const [errores, setErrores] = useState({})
  const [mensaje, setMensaje] = useState('')
  const [enviando, setEnviando] = useState(false)

  const cambiar = (evento) => {
    const { name, type, checked, value } = evento.target
    setDatos({ ...datos, [name]: type === 'checkbox' ? checked : value })
    setErrores({ ...errores, [name]: undefined })
  }

  const enviar = async (envio) => {
    setEnviando(true)
    setMensaje('')
    try {
      await envio()
    } catch (error) {
      setErrores(error.campos ?? {})
      setMensaje(error.message)
      setEnviando(false)
    }
  }

  return { datos, setDatos, errores, mensaje, enviando, cambiar, enviar }
}

function ActivacionDePerfil() {
  const { actualizar } = useSesion()
  const formulario = useFormulario({ nombrePublico: '', whatsapp: '', aceptaNormas: false })
  const { datos, errores, cambiar } = formulario

  const activar = (evento) => {
    evento.preventDefault()
    formulario.enviar(async () => {
      await pedir('/api/cuentas/perfil-organizador', { metodo: 'POST', datos })
      // Con el perfil activado la cuenta suma el permiso de organizador
      await actualizar()
      navegar('/mi-cuenta', { reemplazar: true })
    })
  }

  return (
    <section className="formulario">
      <h1>Activar perfil de organizador</h1>
      <p>Con tu perfil de organizador podés publicar eventos. El nombre y el WhatsApp se muestran en tus eventos.</p>
      <form onSubmit={activar} noValidate>
        <Campo
          etiqueta="Nombre público"
          name="nombrePublico"
          value={datos.nombrePublico}
          onChange={cambiar}
          ayuda="Tu nombre o el de tu grupo, sala o productora."
          error={errores.nombrePublico}
        />
        <Campo
          etiqueta="WhatsApp"
          name="whatsapp"
          type="tel"
          autoComplete="tel"
          value={datos.whatsapp}
          onChange={cambiar}
          ayuda="Celular uruguayo, por ejemplo 099 123 456."
          error={errores.whatsapp}
        />
        <div className="campo">
          <label className="casilla">
            <input
              type="checkbox"
              name="aceptaNormas"
              checked={datos.aceptaNormas}
              onChange={cambiar}
              aria-invalid={errores.aceptaNormas ? true : undefined}
            />
            <span>
              Acepto las{' '}
              <a href="/normas" target="_blank" rel="noreferrer">
                normas de publicación
              </a>
              .
            </span>
          </label>
          {errores.aceptaNormas && <small className="error">{errores.aceptaNormas}</small>}
        </div>
        {formulario.mensaje && (
          <p className="error" role="alert">
            {formulario.mensaje}
          </p>
        )}
        <button type="submit" className="boton" disabled={formulario.enviando}>
          {formulario.enviando ? 'Activando…' : 'Activar perfil'}
        </button>
      </form>
      <p>
        <Enlace a="/mi-cuenta">Volver a mi cuenta</Enlace>
      </p>
    </section>
  )
}

function EdicionDePerfil() {
  const formulario = useFormulario(null)
  const { datos, setDatos, errores, cambiar } = formulario
  const [errorAlCargar, setErrorAlCargar] = useState('')

  useEffect(() => {
    pedir('/api/organizador/perfil')
      .then((perfil) => setDatos({ ...perfil, descripcion: perfil.descripcion ?? '' }))
      .catch((error) => setErrorAlCargar(error.message))
  }, [setDatos])

  const guardar = (evento) => {
    evento.preventDefault()
    formulario.enviar(async () => {
      await pedir('/api/organizador/perfil', { metodo: 'PUT', datos })
      navegar('/mi-cuenta', { reemplazar: true })
    })
  }

  if (errorAlCargar) return <p className="error">{errorAlCargar}</p>
  if (!datos) return <p className="suave">Cargando…</p>

  return (
    <section className="formulario">
      <h1>Editar perfil de organizador</h1>
      <FotoDelPerfil url={datos.fotoUrl} alCambiar={(fotoUrl) => setDatos({ ...datos, fotoUrl })} />
      <form onSubmit={guardar} noValidate>
        <Campo
          etiqueta="Nombre público"
          name="nombrePublico"
          value={datos.nombrePublico}
          onChange={cambiar}
          error={errores.nombrePublico}
        />
        <Campo
          etiqueta="Descripción"
          name="descripcion"
          multilinea
          rows={4}
          value={datos.descripcion}
          onChange={cambiar}
          ayuda="Opcional. Contá qué tipo de eventos organizás."
          error={errores.descripcion}
        />
        <Campo
          etiqueta="WhatsApp"
          name="whatsapp"
          type="tel"
          autoComplete="tel"
          value={datos.whatsapp}
          onChange={cambiar}
          ayuda="Celular uruguayo, por ejemplo 099 123 456."
          error={errores.whatsapp}
        />
        {formulario.mensaje && (
          <p className="error" role="alert">
            {formulario.mensaje}
          </p>
        )}
        <button type="submit" className="boton" disabled={formulario.enviando}>
          {formulario.enviando ? 'Guardando…' : 'Guardar cambios'}
        </button>
      </form>
      <p>
        <Enlace a="/mi-cuenta">Volver a mi cuenta</Enlace>
      </p>
    </section>
  )
}

// RF-51: la foto se sube apenas se elige, por separado del resto del perfil
function FotoDelPerfil({ url, alCambiar }) {
  const [error, setError] = useState('')
  const [subiendo, setSubiendo] = useState(false)

  const elegir = async (evento) => {
    const archivo = evento.target.files[0]
    evento.target.value = ''
    if (!archivo) return
    const problema = errorDeImagen(archivo)
    if (problema) return setError(problema)
    setError('')
    setSubiendo(true)
    const envio = new FormData()
    envio.append('foto', archivo)
    try {
      const perfil = await pedir('/api/organizador/perfil/foto', { metodo: 'PUT', datos: envio })
      alCambiar(perfil.fotoUrl)
    } catch (e) {
      setError(e.campos?.foto ?? e.message)
    }
    setSubiendo(false)
  }

  return (
    <div className="campo foto-del-perfil">
      <span className="etiqueta">Foto</span>
      <div className="fila-foto">
        {url ? <img src={url} alt="Foto del perfil" /> : <div className="sin-foto" aria-hidden="true" />}
        <label className="boton secundario">
          <input type="file" accept="image/jpeg,image/png" onChange={elegir} disabled={subiendo} />
          {subiendo ? 'Subiendo…' : url ? 'Cambiar foto' : 'Elegir foto'}
        </label>
      </div>
      {error ? <small className="error">{error}</small> : <small className="suave">JPG o PNG, hasta 10 MB.</small>}
    </div>
  )
}
