package uy.plan.cuentas;

import java.util.ArrayList;
import java.util.List;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * Convierte un token válido en el usuario autenticado, con los roles que tiene en ese momento (RNF-10). Como se
 * consulta la base en cada solicitud, una cuenta suspendida o eliminada deja de tener acceso aunque su token
 * todavía no haya vencido, y el rol de organizador rige apenas se activa el perfil.
 * <p>
 * Roles: ROLE_USUARIO para toda cuenta común, ROLE_ORGANIZADOR si además activó su perfil de organizador y
 * ROLE_ADMINISTRADOR para las cuentas de administración.
 */
public class UsuarioAutenticado implements Converter<Jwt, AbstractAuthenticationToken> {

	private final UsuarioRepository usuarios;

	public UsuarioAutenticado(UsuarioRepository usuarios) {
		this.usuarios = usuarios;
	}

	@Override
	public AbstractAuthenticationToken convert(Jwt token) {
		Usuario usuario = buscar(token.getSubject());
		return new JwtAuthenticationToken(token, roles(usuario), usuario.getId().toString());
	}

	private Usuario buscar(String subject) {
		long id;
		try {
			id = Long.parseLong(subject);
		}
		catch (NumberFormatException e) {
			throw new InvalidBearerTokenException("El token no identifica a un usuario");
		}
		return usuarios.findById(id)
			.filter(usuario -> !usuario.estaSuspendido())
			.orElseThrow(() -> new InvalidBearerTokenException("La cuenta no existe o está suspendida"));
	}

	private List<GrantedAuthority> roles(Usuario usuario) {
		return roles(usuario, usuarios).stream()
			.map(rol -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + rol))
			.toList();
	}

	/** Roles actuales del usuario, sin el prefijo de Spring Security: USUARIO, ORGANIZADOR o ADMINISTRADOR. */
	static List<String> roles(Usuario usuario, UsuarioRepository usuarios) {
		if (usuario.getRol() == Usuario.Rol.ADMINISTRADOR) {
			return List.of("ADMINISTRADOR");
		}
		List<String> roles = new ArrayList<>(List.of("USUARIO"));
		if (usuarios.esOrganizador(usuario.getId())) {
			roles.add("ORGANIZADOR");
		}
		return roles;
	}
}
