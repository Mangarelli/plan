package uy.plan.poc;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Endpoints públicos: registrarse e iniciar sesión. El inicio de sesión devuelve el token. */
@RestController
@RequestMapping("/api")
public class CuentaController {

	public record Credenciales(@NotBlank @Email String correo, @NotBlank @Size(min = 8) String clave) {}

	public record Token(String token) {}

	private final CuentaService cuentas;

	public CuentaController(CuentaService cuentas) {
		this.cuentas = cuentas;
	}

	@PostMapping("/registro")
	@ResponseStatus(HttpStatus.CREATED)
	public void registrar(@Valid @RequestBody Credenciales datos) {
		cuentas.registrar(datos.correo(), datos.clave());
	}

	@PostMapping("/login")
	public Token iniciarSesion(@RequestBody Credenciales datos) {
		return new Token(cuentas.iniciarSesion(datos.correo(), datos.clave()));
	}
}
