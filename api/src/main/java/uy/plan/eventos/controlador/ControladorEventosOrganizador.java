package uy.plan.eventos.controlador;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import uy.plan.eventos.dto.EventoDelOrganizadorDto;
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

	// CU-20 Consultar mis eventos
	@GetMapping
	public List<EventoDelOrganizadorDto> misEventos(Authentication autenticacion) {
		return servicioEventos.misEventos(Long.valueOf(autenticacion.getName()));
	}

	// CU-19 Publicar un evento: los datos llegan como JSON en la parte "datos" y las imágenes como archivos
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public EventoDto publicar(Authentication autenticacion,
			@Valid @RequestPart("datos") PublicacionEventoDto datos,
			@RequestPart(name = "portada", required = false) MultipartFile portada,
			@RequestPart(name = "galeria", required = false) List<MultipartFile> galeria) {
		return servicioEventos.publicar(Long.valueOf(autenticacion.getName()), datos, portada, galeria);
	}

	// CU-21 Editar un evento: primero se piden sus datos para completar el formulario
	@GetMapping("/{id}")
	public EventoDto paraEditar(Authentication autenticacion, @PathVariable Long id) {
		return servicioEventos.paraEditar(Long.valueOf(autenticacion.getName()), id);
	}

	// Igual que al publicar, más la parte "conservadas": las direcciones de las imágenes que ya tenía y que quedan
	@PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public EventoDto editar(Authentication autenticacion, @PathVariable Long id,
			@Valid @RequestPart("datos") PublicacionEventoDto datos,
			@RequestPart("conservadas") List<String> conservadas,
			@RequestPart(name = "portada", required = false) MultipartFile portada,
			@RequestPart(name = "galeria", required = false) List<MultipartFile> galeria) {
		return servicioEventos.editar(Long.valueOf(autenticacion.getName()), id, datos, conservadas, portada, galeria);
	}

	// CU-22 Inactivar o reactivar un evento: devuelve el evento con su nuevo estado
	@PostMapping("/{id}/inactivar")
	public EventoDelOrganizadorDto inactivar(Authentication autenticacion, @PathVariable Long id) {
		return servicioEventos.inactivar(Long.valueOf(autenticacion.getName()), id);
	}

	@PostMapping("/{id}/reactivar")
	public EventoDelOrganizadorDto reactivar(Authentication autenticacion, @PathVariable Long id) {
		return servicioEventos.reactivar(Long.valueOf(autenticacion.getName()), id);
	}

	// CU-23 Eliminar un evento: es definitivo, por eso la aplicación web pide confirmarlo antes
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void eliminar(Authentication autenticacion, @PathVariable Long id) {
		servicioEventos.eliminar(Long.valueOf(autenticacion.getName()), id);
	}
}
