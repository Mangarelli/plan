package uy.plan.eventos.dto;

import java.time.LocalDateTime;

import uy.plan.eventos.modelo.Evento;

/** Una fila del panel "Mis eventos" (CU-20): el estado es el actual, que decide el propio evento. */
public record EventoDelOrganizadorDto(Long id, String titulo, LocalDateTime fechaInicio, String estado, String portada) {

	public EventoDelOrganizadorDto(Evento evento, LocalDateTime ahora) {
		this(evento.getId(), evento.getTitulo(), evento.getFechaInicio(), evento.estadoActual(ahora).name(),
			evento.getPortada());
	}
}
