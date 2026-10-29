package uy.plan.poc;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Reglas del registro y del inicio de sesión. Es la clase que se prueba de forma unitaria con Mockito. */
@Service
public class CuentaService {

	private final UserDetailsManager usuarios;
	private final PasswordEncoder codificador;
	private final TokenService tokens;

	public CuentaService(UserDetailsManager usuarios, PasswordEncoder codificador, TokenService tokens) {
		this.usuarios = usuarios;
		this.codificador = codificador;
		this.tokens = tokens;
	}

	public void registrar(String correo, String clave) {
		if (usuarios.userExists(correo)) {
			throw new CorreoYaRegistradoException();
		}
		usuarios.createUser(User.withUsername(correo)
			.password(codificador.encode(clave))
			.roles("USUARIO")
			.build());
	}

	// El mismo error para correo inexistente y contraseña incorrecta, para no revelar qué correos están registrados
	public String iniciarSesion(String correo, String clave) {
		UserDetails usuario;
		try {
			usuario = usuarios.loadUserByUsername(correo);
		}
		catch (UsernameNotFoundException e) {
			throw new CredencialesInvalidasException();
		}
		if (!codificador.matches(clave, usuario.getPassword())) {
			throw new CredencialesInvalidasException();
		}
		return tokens.emitir(usuario);
	}

	@ResponseStatus(HttpStatus.CONFLICT)
	public static class CorreoYaRegistradoException extends RuntimeException {
	}

	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	public static class CredencialesInvalidasException extends RuntimeException {
	}
}
