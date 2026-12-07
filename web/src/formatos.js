// Formatos de fechas y precios para mostrar los eventos, en español de Uruguay y con el reloj de 24 horas

const DIA = new Intl.DateTimeFormat('es-UY', { weekday: 'short', day: 'numeric', month: 'short' })
const HORA = new Intl.DateTimeFormat('es-UY', { hour: '2-digit', minute: '2-digit', hourCycle: 'h23' })
const PESOS = new Intl.NumberFormat('es-UY', { maximumFractionDigits: 2 })

// "Vie 20 nov", como en el mockup: sin la coma ni los puntos de las abreviaturas
export function dia(fechaIso) {
  const texto = DIA.format(new Date(fechaIso)).replace(/[.,]/g, '')
  return texto.charAt(0).toUpperCase() + texto.slice(1)
}

// "Vie 20 nov · 21:00"
export function fechaYHora(fechaIso) {
  return `${dia(fechaIso)} · ${hora(fechaIso)}`
}

export function hora(fechaIso) {
  return HORA.format(new Date(fechaIso))
}

// "Gratis" o "$ 300"
export function precio(evento) {
  return evento.gratuito ? 'Gratis' : `$ ${PESOS.format(evento.precio)}`
}
