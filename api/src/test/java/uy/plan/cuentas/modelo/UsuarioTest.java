package uy.plan.cuentas.modelo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static uy.plan.cuentas.UsuariosDePrueba.conEstado;
import static uy.plan.cuentas.UsuariosDePrueba.conRol;
import static uy.plan.cuentas.UsuariosDePrueba.organizador;
import static uy.plan.cuentas.UsuariosDePrueba.usuario;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import uy.plan.comun.excepciones.AccesoDenegadoException;
import uy.plan.comun.excepciones.ConflictoException;
import uy.plan.comun.excepciones.DatoInvalidoException;

/** Reglas que responde el propio usuario (Experto) y el comportamiento de cada rol y estado (polimorfismo). */
class UsuarioTest {

	private final PasswordEncoder codificador = new BCryptPasswordEncoder(4);

	@Test
	void alCrearloSeNormalizanElNombreYElCorreo() {
		Usuario ana = new Usuario("  Ana Pérez ", " Ana@Ejemplo.COM ", "hash");

		assertThat(ana.getNombre()).isEqualTo("Ana Pérez");
		assertThat(ana.getCorreo()).isEqualTo("ana@ejemplo.com");
	}

	@Test
	void reconoceSuContrasenaYRechazaOtra() {
		Usuario ana = usuario(1, "ana@ejemplo.com", codificador.encode("clave1234"));

		assertThat(ana.tieneContrasena("clave1234", codificador)).isTrue();
		assertThat(ana.tieneContrasena("otra1234", codificador)).isFalse();
	}

	@Test
	void unaCuentaActivaPuedeAcceder() {
		Usuario ana = usuario(1, "ana@ejemplo.com", "hash");

		ana.validarAcceso();
	}

	@Test
	void unaCuentaSuspendidaNoPuedeAcceder() {
		Usuario ana = conEstado(usuario(1, "ana@ejemplo.com", "hash"), EstadoCuenta.SUSPENDIDO);

		assertThatThrownBy(ana::validarAcceso)
			.isInstanceOf(AccesoDenegadoException.class)
			.hasMessage("Tu cuenta está suspendida");
	}

	@Test
	void unUsuarioComunTieneElPermisoDeUsuario() {
		assertThat(usuario(1, "ana@ejemplo.com", "hash").getPermisos()).containsExactly("USUARIO");
	}

	@Test
	void conPerfilDeOrganizadorSumaElPermisoDeOrganizador() {
		Usuario ana = organizador(usuario(1, "ana@ejemplo.com", "hash"));

		assertThat(ana.esOrganizador()).isTrue();
		assertThat(ana.getPermisos()).containsExactly("USUARIO", "ORGANIZADOR");
	}

	@Test
	void unAdministradorTieneSoloElPermisoDeAdministrador() {
		Usuario admin = conRol(usuario(1, "admin@ejemplo.com", "hash"), Rol.ADMINISTRADOR);

		assertThat(admin.getPermisos()).containsExactly("ADMINISTRADOR");
	}

	@Test
	void unUsuarioComunActivaSuPerfilDeOrganizador() {
		Usuario ana = usuario(1, "ana@ejemplo.com", "hash");

		PerfilOrganizador perfil = ana.activarPerfilOrganizador("Ana Eventos", "099 123 456");

		assertThat(ana.esOrganizador()).isTrue();
		assertThat(ana.getPerfilOrganizador()).isSameAs(perfil);
		assertThat(perfil.getUsuario()).isSameAs(ana);
		assertThat(ana.getPermisos()).containsExactly("USUARIO", "ORGANIZADOR");
	}

	@Test
	void elPerfilDeOrganizadorSeActivaUnaSolaVez() {
		Usuario ana = organizador(usuario(1, "ana@ejemplo.com", "hash"));

		assertThatThrownBy(() -> ana.activarPerfilOrganizador("Otro nombre", "099 123 456"))
			.isInstanceOf(ConflictoException.class);
	}

	@Test
	void unAdministradorNoPuedeActivarElPerfilDeOrganizador() {
		Usuario admin = conRol(usuario(1, "admin@ejemplo.com", "hash"), Rol.ADMINISTRADOR);

		assertThatThrownBy(() -> admin.activarPerfilOrganizador("Admin", "099 123 456"))
			.isInstanceOf(AccesoDenegadoException.class);
		assertThat(admin.esOrganizador()).isFalse();
	}

	@Test
	void unUsuarioComunPuedeEliminarSuCuentaConSuContrasena() {
		Usuario ana = usuario(1, "ana@ejemplo.com", codificador.encode("clave1234"));

		ana.validarEliminacion("clave1234", codificador);
	}

	@Test
	void conOtraContrasenaNoSePuedeEliminarLaCuenta() {
		Usuario ana = usuario(1, "ana@ejemplo.com", codificador.encode("clave1234"));

		assertThatThrownBy(() -> ana.validarEliminacion("otra1234", codificador))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("contrasena"));
	}

	@Test
	void unAdministradorNoPuedeEliminarSuCuenta() {
		Usuario admin = conRol(usuario(1, "admin@ejemplo.com", codificador.encode("clave1234")), Rol.ADMINISTRADOR);

		assertThatThrownBy(() -> admin.validarEliminacion("clave1234", codificador))
			.isInstanceOf(AccesoDenegadoException.class);
	}
}
