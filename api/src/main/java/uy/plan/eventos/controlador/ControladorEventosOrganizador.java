package uy.plan.eventos.controlador;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import uy.plan.eventos.dto.EventoDto;
import uy.plan.eventos.dto.PublicacionEventoDto;
import uy.plan.eventos.servicios.ServicioEventos;

/** Gestión de los eventos propios del organizador. Está bajo /api/organizador, que exige ese permiso. */
@RestController
@RequestMapping("/api/organizador/eventos")
public class ControladorEventosOrganizador {

	private final ServicioEventos servicioEventos;

	public ControladorEventosOrganizador(ServicioEventos servicioEventos) {
		this.servicioEventos = servicioEventos;
	}

	// CU-19 Publicar un evento
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public EventoDto publicar(Authentication autenticacion, @Valid @RequestBody PublicacionEventoDto datos) {
		return servicioEventos.publicar(Long.valueOf(autenticacion.getName()), datos);
	}
}
