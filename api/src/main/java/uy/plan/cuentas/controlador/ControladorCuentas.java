package uy.plan.cuentas.controlador;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import uy.plan.cuentas.dto.CredencialesDto;
import uy.plan.cuentas.dto.EliminacionCuentaDto;
import uy.plan.cuentas.dto.RegistroDto;
import uy.plan.cuentas.dto.SesionDto;
import uy.plan.cuentas.dto.UsuarioDto;
import uy.plan.cuentas.servicios.ServicioCuentas;

/**
 * Registro (CU-06), inicio de sesión (CU-07), datos de la cuenta con la que se inició sesión y su eliminación
 * (CU-10).
 * <p>
 * El controlador solo recibe la solicitud y llama al servicio; las reglas están en el servicio y en el modelo.
 * Si una regla falla, la excepción la convierte en respuesta el GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/cuentas")
public class ControladorCuentas {

	private final ServicioCuentas servicioCuentas;

	public ControladorCuentas(ServicioCuentas servicioCuentas) {
		this.servicioCuentas = servicioCuentas;
	}

	// Al registrarse, la persona queda con la sesión iniciada
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public SesionDto registrar(@Valid @RequestBody RegistroDto datos) {
		return servicioCuentas.registrar(datos.nombre(), datos.correo(), datos.contrasena());
	}

	@PostMapping("/sesion")
	public SesionDto iniciarSesion(@Valid @RequestBody CredencialesDto credenciales) {
		return servicioCuentas.iniciarSesion(credenciales.correo(), credenciales.contrasena());
	}

	// El nombre de la autenticación es el id del usuario que viaja en el token
	@GetMapping("/yo")
	public UsuarioDto yo(Authentication autenticacion) {
		return servicioCuentas.datos(Long.valueOf(autenticacion.getName()));
	}

	// Después de eliminarla, la aplicación web descarta el token: la cuenta ya no existe y el token deja de valer
	@DeleteMapping("/yo")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void eliminar(Authentication autenticacion, @Valid @RequestBody EliminacionCuentaDto datos) {
		servicioCuentas.eliminar(Long.valueOf(autenticacion.getName()), datos.contrasena());
	}
}
