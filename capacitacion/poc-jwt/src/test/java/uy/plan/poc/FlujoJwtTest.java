package uy.plan.poc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

/**
 * Prueba de integración: arranca la aplicación completa y recorre el flujo real por HTTP, con los filtros de
 * seguridad incluidos. Cada prueba usa un correo distinto porque los usuarios en memoria se comparten.
 */
@SpringBootTest
@AutoConfigureMockMvc
class FlujoJwtTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserDetailsManager usuarios;

	@Autowired
	PasswordEncoder codificador;

	@Test
	void unUsuarioRegistradoAccedeASuPerfilConElToken() throws Exception {
		registrar("luis@ejemplo.com", "clave1234");
		String token = iniciarSesion("luis@ejemplo.com", "clave1234");

		mvc.perform(get("/api/perfil").header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.correo").value("luis@ejemplo.com"))
			.andExpect(jsonPath("$.rol").value("USUARIO"));
	}

	@Test
	void sinTokenNoSeAccedeAlPerfil() throws Exception {
		mvc.perform(get("/api/perfil")).andExpect(status().isUnauthorized());
	}

	@Test
	void unTokenAlteradoSeRechaza() throws Exception {
		registrar("rosa@ejemplo.com", "clave1234");
		String token = iniciarSesion("rosa@ejemplo.com", "clave1234");

		mvc.perform(get("/api/perfil").header("Authorization", "Bearer " + token + "x"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void unUsuarioComunNoAccedeALaAdministracion() throws Exception {
		registrar("eva@ejemplo.com", "clave1234");
		String token = iniciarSesion("eva@ejemplo.com", "clave1234");

		mvc.perform(get("/api/admin/resumen").header("Authorization", "Bearer " + token))
			.andExpect(status().isForbidden());
	}

	@Test
	void elAdministradorAccedeALaAdministracion() throws Exception {
		usuarios.createUser(User.withUsername("jefa@ejemplo.com")
			.password(codificador.encode("clave1234"))
			.roles("ADMINISTRADOR")
			.build());
		String token = iniciarSesion("jefa@ejemplo.com", "clave1234");

		mvc.perform(get("/api/admin/resumen").header("Authorization", "Bearer " + token))
			.andExpect(status().isOk());
	}

	@Test
	void unaContrasenaIncorrectaNoDevuelveToken() throws Exception {
		registrar("hugo@ejemplo.com", "clave1234");

		mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON).content(credenciales("hugo@ejemplo.com", "otra1234")))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void noSePermiteRegistrarseConUnaContrasenaCorta() throws Exception {
		mvc.perform(post("/api/registro").contentType(MediaType.APPLICATION_JSON).content(credenciales("sol@ejemplo.com", "corta")))
			.andExpect(status().isBadRequest());
	}

	@Test
	void noSePermiteRegistrarDosVecesElMismoCorreo() throws Exception {
		registrar("ines@ejemplo.com", "clave1234");

		mvc.perform(post("/api/registro").contentType(MediaType.APPLICATION_JSON).content(credenciales("ines@ejemplo.com", "clave1234")))
			.andExpect(status().isConflict());
	}

	private void registrar(String correo, String clave) throws Exception {
		mvc.perform(post("/api/registro").contentType(MediaType.APPLICATION_JSON).content(credenciales(correo, clave)))
			.andExpect(status().isCreated());
	}

	private String iniciarSesion(String correo, String clave) throws Exception {
		String respuesta = mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON).content(credenciales(correo, clave)))
			.andExpect(status().isOk())
			.andReturn().getResponse().getContentAsString();
		return JsonPath.read(respuesta, "$.token");
	}

	private static String credenciales(String correo, String clave) {
		return """
			{"correo": "%s", "clave": "%s"}""".formatted(correo, clave);
	}
}
