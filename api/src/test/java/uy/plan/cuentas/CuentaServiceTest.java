package uy.plan.cuentas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import uy.plan.comun.ErrorDeSolicitud;
import uy.plan.cuentas.CuentaService.Sesion;

/** Reglas del registro (CU-06) y del inicio de sesión (CU-07), con la base y los tokens simulados. */
class CuentaServiceTest {

	private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
	private final TokenService tokens = mock(TokenService.class);
	private final PasswordEncoder contrasenas = new BCryptPasswordEncoder(4);
	private final CuentaService cuentas = new CuentaService(usuarios, contrasenas, tokens);

	@BeforeEach
	void prepararGuardadoYTokens() {
		when(usuarios.saveAndFlush(any())).thenAnswer(invocacion -> {
			Usuario usuario = invocacion.getArgument(0);
			ReflectionTestUtils.setField(usuario, "id", 1L);
			return usuario;
		});
		when(tokens.emitir(any(Usuario.class))).thenReturn("token");
	}

	@Test
	void alRegistrarseSeGuardaElCorreoNormalizadoYLaContrasenaCifrada() {
		Sesion sesion = cuentas.registrar(" Ana Pérez ", " Ana@Ejemplo.COM ", "clave1234");

		ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
		verify(usuarios).saveAndFlush(guardado.capture());
		assertThat(guardado.getValue().getNombre()).isEqualTo("Ana Pérez");
		assertThat(guardado.getValue().getCorreo()).isEqualTo("ana@ejemplo.com");
		assertThat(guardado.getValue().getContrasenaHash()).isNotEqualTo("clave1234");
		assertThat(contrasenas.matches("clave1234", guardado.getValue().getContrasenaHash())).isTrue();
		assertThat(sesion.token()).isEqualTo("token");
		assertThat(sesion.usuario().roles()).containsExactly("USUARIO");
	}

	@Test
	void noSePermiteRegistrarUnCorreoYaRegistrado() {
		when(usuarios.existsByCorreo("ana@ejemplo.com")).thenReturn(true);

		assertThatThrownBy(() -> cuentas.registrar("Ana", "ANA@ejemplo.com", "clave1234"))
			.isInstanceOfSatisfying(ErrorDeSolicitud.class, e -> assertThat(e.getEstado()).isEqualTo(HttpStatus.CONFLICT));
		verify(usuarios, never()).saveAndFlush(any());
	}

	@Test
	void dosRegistrosSimultaneosConElMismoCorreoTerminanEnCorreoRepetido() {
		doThrow(new DataIntegrityViolationException("uk_usuario_correo")).when(usuarios).saveAndFlush(any());

		assertThatThrownBy(() -> cuentas.registrar("Ana", "ana@ejemplo.com", "clave1234"))
			.isInstanceOfSatisfying(ErrorDeSolicitud.class, e -> assertThat(e.getEstado()).isEqualTo(HttpStatus.CONFLICT));
	}

	@Test
	void unaContrasenaDeMasDe72BytesSeRechaza() {
		assertThatThrownBy(() -> cuentas.registrar("Ana", "ana@ejemplo.com", "ñ".repeat(37) + "1"))
			.isInstanceOfSatisfying(ErrorDeSolicitud.class, e -> assertThat(e.getEstado()).isEqualTo(HttpStatus.BAD_REQUEST));
	}

	@Test
	void conCorreoYContrasenaCorrectosSeIniciaSesion() {
		Usuario ana = existente(2L, "ana@ejemplo.com", "clave1234");
		when(usuarios.esOrganizador(2L)).thenReturn(true);

		Sesion sesion = cuentas.iniciarSesion("Ana@Ejemplo.com", "clave1234");

		assertThat(sesion.token()).isEqualTo("token");
		assertThat(sesion.usuario().id()).isEqualTo(ana.getId());
		assertThat(sesion.usuario().roles()).containsExactly("USUARIO", "ORGANIZADOR");
	}

	@Test
	void conContrasenaIncorrectaNoSeIniciaSesion() {
		existente(2L, "ana@ejemplo.com", "clave1234");

		assertThatThrownBy(() -> cuentas.iniciarSesion("ana@ejemplo.com", "otra1234"))
			.isInstanceOfSatisfying(ErrorDeSolicitud.class, e -> assertThat(e.getEstado()).isEqualTo(HttpStatus.UNAUTHORIZED));
	}

	@Test
	void conUnCorreoNoRegistradoSeDaElMismoMensajeQueConContrasenaIncorrecta() {
		existente(2L, "ana@ejemplo.com", "clave1234");

		String sinCuenta = mensaje(() -> cuentas.iniciarSesion("nadie@ejemplo.com", "clave1234"));
		String contrasenaMal = mensaje(() -> cuentas.iniciarSesion("ana@ejemplo.com", "otra1234"));

		assertThat(sinCuenta).isEqualTo(contrasenaMal);
	}

	@Test
	void unaCuentaSuspendidaNoPuedeIniciarSesion() {
		Usuario ana = existente(2L, "ana@ejemplo.com", "clave1234");
		ReflectionTestUtils.setField(ana, "estado", Usuario.Estado.SUSPENDIDO);

		assertThatThrownBy(() -> cuentas.iniciarSesion("ana@ejemplo.com", "clave1234"))
			.isInstanceOfSatisfying(ErrorDeSolicitud.class, e -> assertThat(e.getEstado()).isEqualTo(HttpStatus.FORBIDDEN));
	}

	@Test
	void unAdministradorTieneSoloElRolDeAdministrador() {
		Usuario admin = existente(3L, "admin@ejemplo.com", "clave1234");
		ReflectionTestUtils.setField(admin, "rol", Usuario.Rol.ADMINISTRADOR);

		assertThat(cuentas.datos(3L).roles()).containsExactly("ADMINISTRADOR");
	}

	private Usuario existente(Long id, String correo, String contrasena) {
		Usuario usuario = new Usuario("Ana", correo, contrasenas.encode(contrasena));
		ReflectionTestUtils.setField(usuario, "id", id);
		when(usuarios.findByCorreo(correo)).thenReturn(Optional.of(usuario));
		when(usuarios.findById(id)).thenReturn(Optional.of(usuario));
		return usuario;
	}

	private static String mensaje(Runnable accion) {
		try {
			accion.run();
		}
		catch (ErrorDeSolicitud e) {
			return e.getMessage();
		}
		throw new AssertionError("Se esperaba un error");
	}
}
