package uy.plan.eventos.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import uy.plan.eventos.modelo.EnlaceExterno;
import uy.plan.eventos.modelo.Evento;

/** Datos de un evento que se envían a la aplicación web. */
public record EventoDto(Long id, String titulo, String descripcion, Long categoriaId, String categoria,
		Long departamentoId, String departamento, LocalDateTime fechaInicio, LocalDateTime fechaFin, BigDecimal precio, boolean gratuito, String direccion,
		BigDecimal latitud, BigDecimal longitud, String estado, String organizador, String portada, List<String> galeria,
		List<EnlaceDto> enlaces) {

	public EventoDto(Evento evento) {
		this(evento.getId(), evento.getTitulo(), evento.getDescripcion(), evento.getCategoria().getId(),
			evento.getCategoria().getNombre(), evento.getDepartamento().getId(), evento.getDepartamento().getNombre(), evento.getFechaInicio(), evento.getFechaFin(), evento.getPrecio(),
			evento.esGratuito(), evento.getDireccion(), evento.getLatitud(), evento.getLongitud(),
			evento.getEstado().name(), evento.getOrganizador().getNombrePublico(), evento.getPortada(), evento.getGaleria(),
			enlaces(evento));
	}

	private static List<EnlaceDto> enlaces(Evento evento) {
		List<EnlaceDto> enlaces = new ArrayList<>();
		for (EnlaceExterno enlace : evento.getEnlaces()) {
			enlaces.add(new EnlaceDto(enlace.getUrl(), enlace.getDescripcion()));
		}
		return enlaces;
	}
}
