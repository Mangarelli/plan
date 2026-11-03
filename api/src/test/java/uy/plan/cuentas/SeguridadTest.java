package uy.plan.cuentas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import uy.plan.comun.SeguridadConfig;

/**
 * Prueba la configuración de seguridad con la cadena de filtros real y la base simulada: emisión y validación
 * del token, acceso por rol (RNF-10), cuentas suspendidas y renovación de la sesión (RNF-11).
 */
@WebMvcTest(SeguridadTest.RutasDePrueba.class)
@Import({ SeguridadConfig.class, TokenService.class, SeguridadTest.RutasDePrueba.class })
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
	TokenService tokens;

	@Autowired
	JwtEncoder codificador;

	@Autowired
	PasswordEncoder contrasenas;

	@MockitoBean
	UsuarioRepository usuarios;

	@Test
	void sinTokenSeRechazaConNoAutenticado() throws Exception {
		mvc.perform(get("/api/prueba")).andExpect(status().isUnauthorized());
	}

	@Test
	void unUsuarioComunAccedeALoGeneralPeroNoAOrganizadorNiAdministracion() throws Exception {
		String token = tokens.emitir(usuario(1, Usuario.Rol.USUARIO, Usuario.Estado.ACTIVO, false));

		pedir("/api/prueba", token).andExpect(status().isOk());
		pedir("/api/organizador/prueba", token).andExpect(status().isForbidden());
		pedir("/api/admin/prueba", token).andExpect(status().isForbidden());
	}

	@Test
	void unOrganizadorAccedeASusRutasPeroNoAAdministracion() throws Exception {
		String token = tokens.emitir(usuario(2, Usuario.Rol.USUARIO, Usuario.Estado.ACTIVO, true));

		pedir("/api/prueba", token).andExpect(status().isOk());
		pedir("/api/organizador/prueba", token).andExpect(status().isOk());
		pedir("/api/admin/prueba", token).andExpect(status().isForbidden());
	}

	@Test
	void unAdministradorAccedeAAdministracion() throws Exception {
		String token = tokens.emitir(usuario(3, Usuario.Rol.ADMINISTRADOR, Usuario.Estado.ACTIVO, false));

		pedir("/api/prueba", token).andExpect(status().isOk());
		pedir("/api/admin/prueba", token).andExpect(status().isOk());
		pedir("/api/organizador/prueba", token).andExpect(status().isForbidden());
	}

	@Test
	void elRolDeOrganizadorRigeApenasSeActivaElPerfil() throws Exception {
		String token = tokens.emitir(usuario(4, Usuario.Rol.USUARIO, Usuario.Estado.ACTIVO, false));
		pedir("/api/organizador/prueba", token).andExpect(status().isForbidden());

		when(usuarios.esOrganizador(4L)).thenReturn(true);
		pedir("/api/organizador/prueba", token).andExpect(status().isOk());
	}

	@Test
	void unaCuentaSuspendidaPierdeElAccesoAunqueSuTokenNoHayaVencido() throws Exception {
		String token = tokens.emitir(usuario(5, Usuario.Rol.USUARIO, Usuario.Estado.SUSPENDIDO, false));

		pedir("/api/prueba", token).andExpect(status().isUnauthorized());
	}

	@Test
	void unaCuentaEliminadaPierdeElAcceso() throws Exception {
		String token = tokens.emitir("99");

		pedir("/api/prueba", token).andExpect(status().isUnauthorized());
	}

	@Test
	void unTokenAlteradoSeRechaza() throws Exception {
		String token = tokens.emitir(usuario(6, Usuario.Rol.USUARIO, Usuario.Estado.ACTIVO, false));

		pedir("/api/prueba", token + "x").andExpect(status().isUnauthorized());
	}

	@Test
	void unTokenVencidoSeRechaza() throws Exception {
		usuario(7, Usuario.Rol.USUARIO, Usuario.Estado.ACTIVO, false);
		String token = emitidoHace(TokenService.VIGENCIA.plusHours(1)).emitir("7");

		pedir("/api/prueba", token).andExpect(status().isUnauthorized());
	}

	@Test
	void conActividadLaSesionSeRenuevaConUnTokenNuevoQueFunciona() throws Exception {
		usuario(8, Usuario.Rol.USUARIO, Usuario.Estado.ACTIVO, false);
		String viejo = emitidoHace(Duration.ofHours(2)).emitir("8");

		String nuevo = pedir("/api/prueba", viejo)
			.andExpect(status().isOk())
			.andExpect(header().exists(TokenService.ENCABEZADO_RENOVADO))
			.andReturn().getResponse().getHeader(TokenService.ENCABEZADO_RENOVADO);

		pedir("/api/prueba", nuevo)
			.andExpect(status().isOk())
			.andExpect(header().doesNotExist(TokenService.ENCABEZADO_RENOVADO));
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

	private TokenService emitidoHace(Duration antiguedad) {
		return new TokenService(codificador, Clock.offset(Clock.systemUTC(), antiguedad.negated()));
	}

	private Usuario usuario(long id, Usuario.Rol rol, Usuario.Estado estado, boolean organizador) {
		Usuario usuario = new Usuario("Ana", "ana" + id + "@ejemplo.com", contrasenas.encode("clave1234"));
		ReflectionTestUtils.setField(usuario, "id", id);
		ReflectionTestUtils.setField(usuario, "rol", rol);
		ReflectionTestUtils.setField(usuario, "estado", estado);
		when(usuarios.findById(id)).thenReturn(Optional.of(usuario));
		when(usuarios.esOrganizador(id)).thenReturn(organizador);
		return usuario;
	}
}
