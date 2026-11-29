package uy.plan.cuentas.servicios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static uy.plan.cuentas.UsuariosDePrueba.conEstado;
import static uy.plan.cuentas.UsuariosDePrueba.organizador;
import static uy.plan.cuentas.UsuariosDePrueba.usuario;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import uy.plan.comun.almacenamiento.AlmacenamientoDeArchivos;
import uy.plan.comun.excepciones.AccesoDenegadoException;
import uy.plan.comun.excepciones.AplicacionException;
import uy.plan.comun.excepciones.ConflictoException;
import uy.plan.comun.excepciones.DatoInvalidoException;
import uy.plan.comun.excepciones.NoAutenticadoException;
import uy.plan.comun.excepciones.NoEncontradoException;
import uy.plan.cuentas.dto.SesionDto;
import uy.plan.cuentas.modelo.EstadoCuenta;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;

/** Pasos del registro (CU-06) y del inicio de sesión (CU-07), con la base y los tokens simulados con Mockito. */
class ServicioCuentasTest {

	private final RepositorioUsuarios usuarios = mock(RepositorioUsuarios.class);
	private final ServicioTokens tokens = mock(ServicioTokens.class);
	private final PasswordEncoder codificador = new BCryptPasswordEncoder(4);
	private final AlmacenamientoDeArchivos almacenamiento = mock(AlmacenamientoDeArchivos.class);
	private final ApplicationEventPublisher avisos = mock(ApplicationEventPublisher.class);
	private final ServicioCuentas servicio = new ServicioCuentas(usuarios, codificador, tokens, almacenamiento, avisos);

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
	void alRegistrarseSeGuardaLaContrasenaCifradaYQuedaLaSesionIniciada() {
		SesionDto sesion = servicio.registrar("Ana Pérez", " Ana@Ejemplo.COM ", "clave1234");

		ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
		verify(usuarios).saveAndFlush(guardado.capture());
		assertThat(guardado.getValue().getCorreo()).isEqualTo("ana@ejemplo.com");
		assertThat(guardado.getValue().tieneContrasena("clave1234", codificador)).isTrue();
		assertThat(sesion.token()).isEqualTo("token");
		assertThat(sesion.usuario().roles()).containsExactly("USUARIO");
	}

	@Test
	void noSePermiteRegistrarUnCorreoYaRegistrado() {
		when(usuarios.existsByCorreo("ana@ejemplo.com")).thenReturn(true);

		assertThatThrownBy(() -> servicio.registrar("Ana", "ANA@ejemplo.com", "clave1234"))
			.isInstanceOf(ConflictoException.class);
		verify(usuarios, never()).saveAndFlush(any());
	}

	@Test
	void dosRegistrosSimultaneosConElMismoCorreoTerminanEnCorreoRepetido() {
		doThrow(new DataIntegrityViolationException("uk_usuario_correo")).when(usuarios).saveAndFlush(any());

		assertThatThrownBy(() -> servicio.registrar("Ana", "ana@ejemplo.com", "clave1234"))
			.isInstanceOf(ConflictoException.class);
	}

	@Test
	void unaContrasenaDeMasDe72BytesSeRechaza() {
		assertThatThrownBy(() -> servicio.registrar("Ana", "ana@ejemplo.com", "ñ".repeat(37) + "1"))
			.isExactlyInstanceOf(AplicacionException.class);
	}

	@Test
	void conCorreoYContrasenaCorrectosSeIniciaSesion() {
		existente(organizador(usuario(2, "ana@ejemplo.com", codificador.encode("clave1234"))));

		SesionDto sesion = servicio.iniciarSesion("Ana@Ejemplo.com", "clave1234");

		assertThat(sesion.token()).isEqualTo("token");
		assertThat(sesion.usuario().id()).isEqualTo(2L);
		assertThat(sesion.usuario().roles()).containsExactly("USUARIO", "ORGANIZADOR");
	}

	@Test
	void conContrasenaIncorrectaNoSeIniciaSesion() {
		existente(usuario(2, "ana@ejemplo.com", codificador.encode("clave1234")));

		assertThatThrownBy(() -> servicio.iniciarSesion("ana@ejemplo.com", "otra1234"))
			.isInstanceOf(NoAutenticadoException.class);
	}

	@Test
	void conUnCorreoNoRegistradoSeDaElMismoMensajeQueConContrasenaIncorrecta() {
		existente(usuario(2, "ana@ejemplo.com", codificador.encode("clave1234")));

		String sinCuenta = mensaje(() -> servicio.iniciarSesion("nadie@ejemplo.com", "clave1234"));
		String contrasenaMal = mensaje(() -> servicio.iniciarSesion("ana@ejemplo.com", "otra1234"));

		assertThat(sinCuenta).isEqualTo(contrasenaMal);
	}

	@Test
	void unaCuentaSuspendidaNoPuedeIniciarSesion() {
		existente(conEstado(usuario(2, "ana@ejemplo.com", codificador.encode("clave1234")), EstadoCuenta.SUSPENDIDO));

		assertThatThrownBy(() -> servicio.iniciarSesion("ana@ejemplo.com", "clave1234"))
			.isInstanceOf(AccesoDenegadoException.class);
	}

	@Test
	void losDatosDeUnaCuentaInexistenteNoSeEncuentran() {
		assertThatThrownBy(() -> servicio.datos(99L)).isInstanceOf(NoEncontradoException.class);
	}

	@Test
	void conLaContrasenaCorrectaSeEliminaLaCuenta() {
		Usuario ana = usuario(2, "ana@ejemplo.com", codificador.encode("clave1234"));
		existente(ana);

		servicio.eliminar(2L, "clave1234");

		verify(usuarios).delete(ana);
	}

	@Test
	void alEliminarLaCuentaSeAvisaALosObservadoresYSeBorraLaFotoDelPerfil() {
		Usuario ana = organizador(usuario(2, "ana@ejemplo.com", codificador.encode("clave1234")));
		ana.getPerfilOrganizador().cambiarFoto("/archivos/foto.jpg");
		existente(ana);

		servicio.eliminar(2L, "clave1234");

		verify(avisos).publishEvent(new CuentaPorEliminarse(2L));
		verify(almacenamiento).eliminarAlConfirmar("/archivos/foto.jpg");
		verify(usuarios).delete(ana);
	}

	@Test
	void conOtraContrasenaNoSeEliminaLaCuenta() {
		existente(usuario(2, "ana@ejemplo.com", codificador.encode("clave1234")));

		assertThatThrownBy(() -> servicio.eliminar(2L, "otra1234")).isInstanceOf(DatoInvalidoException.class);
		verify(usuarios, never()).delete(any());
	}

	private void existente(Usuario usuario) {
		when(usuarios.findByCorreo(usuario.getCorreo())).thenReturn(Optional.of(usuario));
		when(usuarios.findById(usuario.getId())).thenReturn(Optional.of(usuario));
	}

	private static String mensaje(Runnable accion) {
		try {
			accion.run();
		}
		catch (AplicacionException e) {
			return e.getMessage();
		}
		throw new AssertionError("Se esperaba un error");
	}
}
