package uy.plan.cuentas.servicios;

import java.nio.charset.StandardCharsets;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import uy.plan.comun.almacenamiento.AlmacenamientoDeArchivos;
import uy.plan.comun.excepciones.AplicacionException;
import uy.plan.comun.excepciones.ConflictoException;
import uy.plan.comun.excepciones.NoAutenticadoException;
import uy.plan.comun.excepciones.NoEncontradoException;
import uy.plan.cuentas.dto.SesionDto;
import uy.plan.cuentas.dto.UsuarioDto;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;

/**
 * Registro (CU-06), inicio de sesión (CU-07) y eliminación de la cuenta (CU-10). Las reglas que dependen de los
 * datos del usuario las responde el propio {@link Usuario}; este servicio coordina los pasos y el acceso a la base.
 * <p>
 * El cierre de sesión no pasa por el servidor: como no guarda sesiones, alcanza con que la aplicación web
 * descarte el token.
 */
@Service
public class ServicioCuentas {

	// BCrypt solo considera los primeros 72 bytes de la contraseña
	private static final int MAXIMO_BYTES_CONTRASENA = 72;

	private final RepositorioUsuarios usuarios;
	private final PasswordEncoder codificador;
	private final ServicioTokens tokens;
	private final AlmacenamientoDeArchivos almacenamiento;
	private final ApplicationEventPublisher avisos;

	public ServicioCuentas(RepositorioUsuarios usuarios, PasswordEncoder codificador, ServicioTokens tokens,
			AlmacenamientoDeArchivos almacenamiento, ApplicationEventPublisher avisos) {
		this.usuarios = usuarios;
		this.codificador = codificador;
		this.tokens = tokens;
		this.almacenamiento = almacenamiento;
		this.avisos = avisos;
	}

	@Transactional
	public SesionDto registrar(String nombre, String correo, String contrasena) {
		// 1. Validar el largo de la contraseña
		if (contrasena.getBytes(StandardCharsets.UTF_8).length > MAXIMO_BYTES_CONTRASENA) {
			throw new AplicacionException("La contraseña es demasiado larga");
		}

		// 2. Validar que el correo no esté registrado (RF-03)
		if (usuarios.existsByCorreo(Usuario.normalizarCorreo(correo))) {
			throw new ConflictoException("Ya existe una cuenta con ese correo");
		}

		// 3. Crear la cuenta con la contraseña cifrada (RNF-08)
		Usuario usuario = new Usuario(nombre, correo, codificador.encode(contrasena));
		try {
			usuario = usuarios.saveAndFlush(usuario);
		}
		catch (DataIntegrityViolationException e) {
			// Dos registros simultáneos con el mismo correo: la restricción de unicidad de la base frena el segundo
			throw new ConflictoException("Ya existe una cuenta con ese correo");
		}

		// 4. Dejar la sesión iniciada
		return abrirSesion(usuario);
	}

	@Transactional(readOnly = true)
	public SesionDto iniciarSesion(String correo, String contrasena) {
		// 1. Buscar la cuenta por correo
		Usuario usuario = usuarios.findByCorreo(Usuario.normalizarCorreo(correo)).orElse(null);

		// 2. Validar credenciales: el mismo mensaje si el correo no existe o si la contraseña no coincide,
		// para no revelar qué correos están registrados
		if (usuario == null || !usuario.tieneContrasena(contrasena, codificador)) {
			throw new NoAutenticadoException("El correo o la contraseña no son correctos");
		}

		// 3. Validar el estado de la cuenta (RF-90); se hace después de la contraseña para no revelar el estado
		// de cuentas ajenas
		usuario.validarAcceso();

		// 4. Emitir el token
		return abrirSesion(usuario);
	}

	/**
	 * Elimina la cuenta con todos sus datos personales (RF-11, RNF-13). La base borra en cascada el perfil de
	 * organizador, sus eventos y las interacciones de la cuenta ("me gusta", calendario, seguimientos, reportes y
	 * notificaciones); los destacados pagos se conservan sin el evento para el historial de ingresos (script V3).
	 */
	@Transactional
	public void eliminar(Long usuarioId, String contrasena) {
		// 1. Buscar la cuenta
		Usuario usuario = usuarios.findById(usuarioId).orElse(null);
		if (usuario == null) {
			throw new NoEncontradoException("La cuenta no existe");
		}

		// 2. Validar que se pueda eliminar y que la contraseña sea la correcta (Experto)
		usuario.validarEliminacion(contrasena, codificador);

		// 3. Avisar que la cuenta se va a eliminar (patrón Observador): cada módulo borra sus archivos, como las
		// imágenes de los eventos del organizador
		avisos.publishEvent(new CuentaPorEliminarse(usuarioId));

		// 4. Borrar la foto del perfil de organizador, si tiene, cuando la base confirme la eliminación
		if (usuario.esOrganizador()) {
			almacenamiento.eliminarAlConfirmar(usuario.getPerfilOrganizador().getFotoUrl());
		}

		// 5. Eliminarla; la base borra en cascada el perfil, los eventos y las interacciones
		usuarios.delete(usuario);
	}

	@Transactional(readOnly = true)
	public UsuarioDto datos(Long usuarioId) {
		Usuario usuario = usuarios.findById(usuarioId).orElse(null);
		if (usuario == null) {
			throw new NoEncontradoException("La cuenta no existe");
		}
		return new UsuarioDto(usuario);
	}

	private SesionDto abrirSesion(Usuario usuario) {
		return new SesionDto(tokens.emitir(usuario), new UsuarioDto(usuario));
	}
}
