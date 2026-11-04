package uy.plan.cuentas.seguridad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static uy.plan.cuentas.UsuariosDePrueba.conEstado;
import static uy.plan.cuentas.UsuariosDePrueba.conRol;
import static uy.plan.cuentas.UsuariosDePrueba.organizador;
import static uy.plan.cuentas.UsuariosDePrueba.usuario;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import uy.plan.comun.seguridad.ConfiguracionSeguridad;
import uy.plan.cuentas.modelo.EstadoCuenta;
import uy.plan.cuentas.modelo.Rol;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;
import uy.plan.cuentas.servicios.ServicioTokens;

/**
 * Prueba la configuración de seguridad con la cadena de filtros real y la base simulada: emisión y validación
 * del token, acceso por permisos (RNF-10), cuentas suspendidas y renovación de la sesión (RNF-11).
 */
@WebMvcTest(SeguridadTest.RutasDePrueba.class)
@Import({ ConfiguracionSeguridad.class, ServicioTokens.class, SeguridadTest.RutasDePrueba.class })
class SeguridadTest {

	@RestController
	static class RutasDePrueba {

		@GetMapping("/api/prueba")
		String cualquierUsuario() {
			return "ok";
		}

		@GetMapping("/api/organizador/prueba")
		String organizador() {
			return "ok";
		}

		@GetMapping("/api/admin/prueba")
		String administrador() {
			return "ok";
		}
	}

	@Autowired
	MockMvc mvc;

	@Autowired
	ServicioTokens tokens;

	@Autowired
	JwtEncoder codificador;

	@Autowired
	PasswordEncoder contrasenas;

	@MockitoBean
	RepositorioUsuarios usuarios;

	@Test
	void sinTokenSeRechazaConNoAutenticado() throws Exception {
		mvc.perform(get("/api/prueba")).andExpect(status().isUnauthorized());
	}

	@Test
	void unUsuarioComunAccedeALoGeneralPeroNoAOrganizadorNiAdministracion() throws Exception {
		String token = tokens.emitir(existente(usuario(1, "ana@ejemplo.com", "hash")));

		pedir("/api/prueba", token).andExpect(status().isOk());
		pedir("/api/organizador/prueba", token).andExpect(status().isForbidden());
		pedir("/api/admin/prueba", token).andExpect(status().isForbidden());
	}

	@Test
	void unOrganizadorAccedeASusRutasPeroNoAAdministracion() throws Exception {
		String token = tokens.emitir(existente(organizador(usuario(2, "ana@ejemplo.com", "hash"))));

		pedir("/api/prueba", token).andExpect(status().isOk());
		pedir("/api/organizador/prueba", token).andExpect(status().isOk());
		pedir("/api/admin/prueba", token).andExpect(status().isForbidden());
	}

	@Test
	void unAdministradorAccedeAAdministracion() throws Exception {
		String token = tokens.emitir(existente(conRol(usuario(3, "admin@ejemplo.com", "hash"), Rol.ADMINISTRADOR)));

		pedir("/api/prueba", token).andExpect(status().isOk());
		pedir("/api/admin/prueba", token).andExpect(status().isOk());
		pedir("/api/organizador/prueba", token).andExpect(status().isForbidden());
	}

	@Test
	void elPermisoDeOrganizadorRigeApenasSeActivaElPerfil() throws Exception {
		Usuario ana = existente(usuario(4, "ana@ejemplo.com", "hash"));
		String token = tokens.emitir(ana);
		pedir("/api/organizador/prueba", token).andExpect(status().isForbidden());

		organizador(ana);
		pedir("/api/organizador/prueba", token).andExpect(status().isOk());
	}

	@Test
	void unaCuentaSuspendidaPierdeElAccesoAunqueSuTokenNoHayaVencido() throws Exception {
		String token = tokens.emitir(existente(conEstado(usuario(5, "ana@ejemplo.com", "hash"), EstadoCuenta.SUSPENDIDO)));

		pedir("/api/prueba", token).andExpect(status().isUnauthorized());
	}

	@Test
	void unaCuentaEliminadaPierdeElAcceso() throws Exception {
		String token = tokens.emitir("99");

		pedir("/api/prueba", token).andExpect(status().isUnauthorized());
	}

	@Test
	void unTokenQueNoIdentificaAUnUsuarioSeRechaza() throws Exception {
		String token = tokens.emitir("no-es-un-numero");

		pedir("/api/prueba", token).andExpect(status().isUnauthorized());
	}

	@Test
	void unTokenAlteradoSeRechaza() throws Exception {
		String token = tokens.emitir(existente(usuario(6, "ana@ejemplo.com", "hash")));

		pedir("/api/prueba", token + "x").andExpect(status().isUnauthorized());
	}

	@Test
	void unTokenVencidoSeRechaza() throws Exception {
		existente(usuario(7, "ana@ejemplo.com", "hash"));
		String token = emitidoHace(ServicioTokens.VIGENCIA.plusHours(1)).emitir("7");

		pedir("/api/prueba", token).andExpect(status().isUnauthorized());
	}

	@Test
	void conActividadLaSesionSeRenuevaConUnTokenNuevoQueFunciona() throws Exception {
		existente(usuario(8, "ana@ejemplo.com", "hash"));
		String viejo = emitidoHace(Duration.ofHours(2)).emitir("8");

		String nuevo = pedir("/api/prueba", viejo)
			.andExpect(status().isOk())
			.andExpect(header().exists(ServicioTokens.ENCABEZADO_RENOVADO))
			.andReturn().getResponse().getHeader(ServicioTokens.ENCABEZADO_RENOVADO);

		pedir("/api/prueba", nuevo)
			.andExpect(status().isOk())
			.andExpect(header().doesNotExist(ServicioTokens.ENCABEZADO_RENOVADO));
	}

	@Test
	void lasContrasenasSeGuardanConBCrypt() {
		String hash = contrasenas.encode("clave1234");

		assertThat(hash).startsWith("$2").isNotEqualTo("clave1234");
		assertThat(contrasenas.matches("clave1234", hash)).isTrue();
		assertThat(contrasenas.matches("otra1234", hash)).isFalse();
	}

	private ResultActions pedir(String ruta, String token) throws Exception {
		return mvc.perform(get(ruta).header("Authorization", "Bearer " + token));
	}

	private ServicioTokens emitidoHace(Duration antiguedad) {
		return new ServicioTokens(codificador, Clock.offset(Clock.systemUTC(), antiguedad.negated()));
	}

	private Usuario existente(Usuario usuario) {
		when(usuarios.findById(usuario.getId())).thenReturn(Optional.of(usuario));
		return usuario;
	}
}
