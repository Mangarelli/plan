package uy.plan.cuentas.seguridad;

import java.util.ArrayList;
import java.util.List;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import uy.plan.comun.excepciones.AccesoDenegadoException;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;

/**
 * Convierte un token válido en el usuario autenticado, con los permisos que tiene en ese momento (RNF-10). Como
 * se consulta la base en cada solicitud, una cuenta suspendida o eliminada deja de tener acceso aunque su token
 * todavía no haya vencido, y el permiso de organizador rige apenas se activa el perfil.
 */
public class UsuarioAutenticado implements Converter<Jwt, AbstractAuthenticationToken> {

	private final RepositorioUsuarios usuarios;

	public UsuarioAutenticado(RepositorioUsuarios usuarios) {
		this.usuarios = usuarios;
	}

	@Override
	public AbstractAuthenticationToken convert(Jwt token) {
		// 1. Buscar al usuario que identifica el token
		Usuario usuario = buscar(token.getSubject());

		// 2. Validar que la cuenta pueda usar la plataforma; si no, la solicitud se rechaza con 401
		try {
			usuario.validarAcceso();
		}
		catch (AccesoDenegadoException e) {
			throw new InvalidBearerTokenException(e.getMessage());
		}

		// 3. Pasar los permisos del usuario al formato de Spring Security (ROLE_USUARIO, ROLE_ORGANIZADOR...)
		List<GrantedAuthority> permisos = new ArrayList<>();
		for (String permiso : usuario.getPermisos()) {
			permisos.add(new SimpleGrantedAuthority("ROLE_" + permiso));
		}
		return new JwtAuthenticationToken(token, permisos, usuario.getId().toString());
	}

	private Usuario buscar(String subject) {
		long id;
		try {
			id = Long.parseLong(subject);
		}
		catch (NumberFormatException e) {
			throw new InvalidBearerTokenException("El token no identifica a un usuario");
		}
		Usuario usuario = usuarios.findById(id).orElse(null);
		if (usuario == null) {
			throw new InvalidBearerTokenException("La cuenta no existe");
		}
		return usuario;
	}
}
