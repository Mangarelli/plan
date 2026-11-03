package uy.plan.cuentas;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import uy.plan.cuentas.CuentaService.DatosDeUsuario;
import uy.plan.cuentas.CuentaService.Sesion;

/** Registro (CU-06), inicio de sesión (CU-07) y datos de la cuenta con la que se inició sesión. */
@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {

	public record DatosDeRegistro(
			@NotBlank(message = "Ingresá tu nombre")
			@Size(max = 100, message = "El nombre puede tener hasta 100 caracteres")
			String nombre,

			@NotBlank(message = "Ingresá tu correo")
			@Email(message = "Ingresá un correo válido")
			@Size(max = 254, message = "El correo es demasiado largo")
			String correo,

			// RF-02: al menos 8 caracteres, con letras y números
			@NotNull(message = "Ingresá una contraseña")
			@Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).{8,}$", message = "La contraseña debe tener al menos 8 caracteres, con letras y números")
			String contrasena,

			// RF-04
			@AssertTrue(message = "Para registrarte tenés que aceptar los términos de uso y la política de privacidad")
			boolean aceptaTerminos) {
	}

	public record Credenciales(
			@NotBlank(message = "Ingresá tu correo") String correo,
			@NotBlank(message = "Ingresá tu contraseña") String contrasena) {
	}

	private final CuentaService cuentas;

	public CuentaController(CuentaService cuentas) {
		this.cuentas = cuentas;
	}

	// Al registrarse, la persona queda con la sesión iniciada
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Sesion registrar(@Valid @RequestBody DatosDeRegistro datos) {
		return cuentas.registrar(datos.nombre(), datos.correo(), datos.contrasena());
	}

	@PostMapping("/sesion")
	public Sesion iniciarSesion(@Valid @RequestBody Credenciales credenciales) {
		return cuentas.iniciarSesion(credenciales.correo(), credenciales.contrasena());
	}

	@GetMapping("/yo")
	public DatosDeUsuario yo(Authentication autenticacion) {
		return cuentas.datos(Long.valueOf(autenticacion.getName()));
	}
}
