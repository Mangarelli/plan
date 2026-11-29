package uy.plan.cuentas.controlador;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import uy.plan.cuentas.dto.ActivacionPerfilDto;
import uy.plan.cuentas.dto.EdicionPerfilDto;
import uy.plan.cuentas.dto.PerfilOrganizadorDto;
import uy.plan.cuentas.servicios.ServicioPerfilOrganizador;

/**
 * Perfil de organizador (CU-18). Activarlo está disponible para cualquier usuario registrado; consultarlo y
 * editarlo está bajo /api/organizador, que exige el permiso de organizador.
 */
@RestController
public class ControladorPerfilOrganizador {

	private final ServicioPerfilOrganizador servicioPerfil;

	public ControladorPerfilOrganizador(ServicioPerfilOrganizador servicioPerfil) {
		this.servicioPerfil = servicioPerfil;
	}

	@PostMapping("/api/cuentas/perfil-organizador")
	@ResponseStatus(HttpStatus.CREATED)
	public PerfilOrganizadorDto activar(Authentication autenticacion, @Valid @RequestBody ActivacionPerfilDto datos) {
		return servicioPerfil.activar(usuarioId(autenticacion), datos.nombrePublico(), datos.whatsapp());
	}

	@GetMapping("/api/organizador/perfil")
	public PerfilOrganizadorDto consultar(Authentication autenticacion) {
		return servicioPerfil.consultar(usuarioId(autenticacion));
	}

	@PutMapping("/api/organizador/perfil")
	public PerfilOrganizadorDto editar(Authentication autenticacion, @Valid @RequestBody EdicionPerfilDto datos) {
		return servicioPerfil.editar(usuarioId(autenticacion), datos.nombrePublico(), datos.descripcion(), datos.whatsapp());
	}

	// RF-51: la foto del perfil llega como archivo
	@PutMapping(path = "/api/organizador/perfil/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public PerfilOrganizadorDto cambiarFoto(Authentication autenticacion, @RequestPart("foto") MultipartFile foto) {
		return servicioPerfil.cambiarFoto(usuarioId(autenticacion), foto);
	}

	// El nombre de la autenticación es el id del usuario que viaja en el token
	private static Long usuarioId(Authentication autenticacion) {
		return Long.valueOf(autenticacion.getName());
	}
}
