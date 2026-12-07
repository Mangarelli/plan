package uy.plan.eventos.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import uy.plan.eventos.modelo.Evento;

/** Lo que muestra cada evento en el listado del departamento (CU-01): lo justo para elegir cuál abrir. */
public record EventoResumenDto(Long id, String titulo, String categoria, LocalDateTime fechaInicio,
		LocalDateTime fechaFin, BigDecimal precio, boolean gratuito, String direccion, String portada) {

	public EventoResumenDto(Evento evento) {
		this(evento.getId(), evento.getTitulo(), evento.getCategoria().getNombre(), evento.getFechaInicio(),
			evento.getFechaFin(), evento.getPrecio(), evento.esGratuito(), evento.getDireccion(), evento.getPortada());
	}
}
