import { useId } from 'react'

// Campo de formulario con su etiqueta, una ayuda opcional y el mensaje de error que devuelve el servidor.
// Si hay error, se muestra en lugar de la ayuda. Con multilinea, el campo es un área de texto.
export default function Campo({ etiqueta, error, ayuda, multilinea = false, ...entrada }) {
  const Entrada = multilinea ? 'textarea' : 'input'
  const id = useId()
  const idAyuda = ayuda && !error ? `${id}-ayuda` : undefined
  const idError = error ? `${id}-error` : undefined
  return (
    <div className="campo">
      <label htmlFor={id}>{etiqueta}</label>
      <Entrada
        id={id}
        aria-invalid={error ? true : undefined}
        aria-describedby={[idAyuda, idError].filter(Boolean).join(' ') || undefined}
        {...entrada}
      />
      {idAyuda && (
        <small id={idAyuda} className="suave">
          {ayuda}
        </small>
      )}
      {error && (
        <small id={idError} className="error">
          {error}
        </small>
      )}
    </div>
  )
}
