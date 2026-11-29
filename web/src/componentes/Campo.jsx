import { useId } from 'react'

// Campo de formulario con su etiqueta, una ayuda opcional y el mensaje de error que devuelve el servidor (RNF-04).
// Si hay error, se muestra en lugar de la ayuda. Con multilinea, el campo es un área de texto; con opciones, una
// lista desplegable de { id, nombre }.
export default function Campo({ etiqueta, error, ayuda, multilinea = false, opciones, ...entrada }) {
  const id = useId()
  const idAyuda = ayuda && !error ? `${id}-ayuda` : undefined
  const idError = error ? `${id}-error` : undefined
  const atributos = {
    id,
    'aria-invalid': error ? true : undefined,
    'aria-describedby': [idAyuda, idError].filter(Boolean).join(' ') || undefined,
    ...entrada,
  }

  let control
  if (opciones) {
    control = (
      <select {...atributos}>
        <option value="">Elegí una opción</option>
        {opciones.map((opcion) => (
          <option key={opcion.id} value={opcion.id}>
            {opcion.nombre}
          </option>
        ))}
      </select>
    )
  } else if (multilinea) {
    control = <textarea {...atributos} />
  } else {
    control = <input {...atributos} />
  }

  return (
    <div className="campo">
      <label htmlFor={id}>{etiqueta}</label>
      {control}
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
