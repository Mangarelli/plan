package uy.plan.cuentas;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import uy.plan.comun.ErrorDeSolicitud;

/**
 * Registro (CU-06) e inicio de sesión (CU-07). El cierre de sesión no pasa por el servidor: como no guarda
 * sesiones, alcanza con que la aplicación web descarte el token.
 */
@Service
public class CuentaService {

	public record DatosDeUsuario(Long id, String nombre, String correo, List<String> roles) {}

	public record Sesion(String token, DatosDeUsuario usuario) {}

	// BCrypt solo considera los primeros 72 bytes de la contraseña
	private static final int MAXIMO_BYTES_CONTRASENA = 72;

	private final UsuarioRepository usuarios;
	private final PasswordEncoder contrasenas;
	private final TokenService tokens;

	public CuentaService(UsuarioRepository usuarios, PasswordEncoder contrasenas, TokenService tokens) {
		this.usuarios = usuarios;
		this.contrasenas = contrasenas;
		this.tokens = tokens;
	}

	@Transactional
	public Sesion registrar(String nombre, String correo, String contrasena) {
		String correoNormalizado = normalizar(correo);
		if (contrasena.getBytes(StandardCharsets.UTF_8).length > MAXIMO_BYTES_CONTRASENA) {
			throw new ErrorDeSolicitud(HttpStatus.BAD_REQUEST, "La contraseña es demasiado larga");
		}
		// RF-03; la restricción de unicidad de la base cubre además dos registros simultáneos con el mismo correo
		if (usuarios.existsByCorreo(correoNormalizado)) {
			throw correoYaRegistrado();
		}
		Usuario usuario;
		try {
			usuario = usuarios.saveAndFlush(new Usuario(nombre.strip(), correoNormalizado, contrasenas.encode(contrasena)));
		}
		catch (DataIntegrityViolationException e) {
			throw correoYaRegistrado();
		}
		return abrirSesion(usuario);
	}

	@Transactional(readOnly = true)
	public Sesion iniciarSesion(String correo, String contrasena) {
		Usuario usuario = usuarios.findByCorreo(normalizar(correo))
			.filter(encontrado -> contrasenas.matches(contrasena, encontrado.getContrasenaHash()))
			.orElseThrow(() -> new ErrorDeSolicitud(HttpStatus.UNAUTHORIZED, "El correo o la contraseña no son correctos"));
		// RF-90; se informa solo después de comprobar la contraseña, para no revelar el estado de cuentas ajenas
		if (usuario.estaSuspendido()) {
			throw new ErrorDeSolicitud(HttpStatus.FORBIDDEN, "Tu cuenta está suspendida");
		}
		return abrirSesion(usuario);
	}

	@Transactional(readOnly = true)
	public DatosDeUsuario datos(Long usuarioId) {
		return usuarios.findById(usuarioId)
			.map(this::datos)
			.orElseThrow(() -> new ErrorDeSolicitud(HttpStatus.NOT_FOUND, "La cuenta no existe"));
	}

	private Sesion abrirSesion(Usuario usuario) {
		return new Sesion(tokens.emitir(usuario), datos(usuario));
	}

	private DatosDeUsuario datos(Usuario usuario) {
		return new DatosDeUsuario(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), UsuarioAutenticado.roles(usuario, usuarios));
	}

	private static String normalizar(String correo) {
		return correo.strip().toLowerCase(Locale.ROOT);
	}

	private static ErrorDeSolicitud correoYaRegistrado() {
		return new ErrorDeSolicitud(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
	}
}
