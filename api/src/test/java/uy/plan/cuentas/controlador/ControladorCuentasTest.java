package uy.plan.cuentas.controlador;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

import uy.plan.comun.almacenamiento.AlmacenamientoDeArchivos;
import uy.plan.comun.excepciones.GlobalExceptionHandler;
import uy.plan.comun.imagenes.OptimizadorDeImagenes;
import uy.plan.comun.seguridad.ConfiguracionSeguridad;
import uy.plan.cuentas.modelo.EstadoCuenta;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;
import uy.plan.cuentas.servicios.ServicioCuentas;
import uy.plan.cuentas.servicios.ServicioTokens;

/**
 * Recorre por HTTP el registro (CU-06) y el inicio de sesión (CU-07) con la seguridad activa. La base se simula
 * con un mapa en memoria detrás del repositorio.
 */
@WebMvcTest(ControladorCuentas.class)
@Import({ ConfiguracionSeguridad.class, ServicioTokens.class, ServicioCuentas.class, GlobalExceptionHandler.class,
		OptimizadorDeImagenes.class })
class ControladorCuentasTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	PasswordEncoder contrasenas;

	@MockitoBean
	AlmacenamientoDeArchivos almacenamiento;

	@MockitoBean
	RepositorioUsuarios usuarios;

	private final Map<String, Usuario> porCorreo = new HashMap<>();

	@BeforeEach
	void simularBase() {
		when(usuarios.existsByCorreo(any())).thenAnswer(i -> porCorreo.containsKey(i.<String>getArgument(0)));
		when(usuarios.findByCorreo(any())).thenAnswer(i -> Optional.ofNullable(porCorreo.get(i.<String>getArgument(0))));
		when(usuarios.findById(any())).thenAnswer(i -> porCorreo.values().stream().filter(u -> u.getId().equals(i.getArgument(0))).findFirst());
		when(usuarios.saveAndFlush(any())).thenAnswer(i -> {
			Usuario usuario = i.getArgument(0);
			ReflectionTestUtils.setField(usuario, "id", porCorreo.size() + 1L);
			porCorreo.put(usuario.getCorreo(), usuario);
			return usuario;
		});
		doAnswer(i -> porCorreo.remove(i.<Usuario>getArgument(0).getCorreo())).when(usuarios).delete(any());
	}

	@Test
	void alRegistrarseQuedaLaSesionIniciadaYSePuedenConsultarLosDatos() throws Exception {
		String respuesta = registrar("Ana Pérez", "ana@ejemplo.com", "clave1234", true)
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.usuario.nombre").value("Ana Pérez"))
			.andExpect(jsonPath("$.usuario.roles[0]").value("USUARIO"))
			.andReturn().getResponse().getContentAsString();
		String token = JsonPath.read(respuesta, "$.token");

		mvc.perform(get("/api/cuentas/yo").header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.correo").value("ana@ejemplo.com"));
	}

	@Test
	void sinAceptarLosTerminosNoSePuedeRegistrar() throws Exception {
		registrar("Ana", "ana@ejemplo.com", "clave1234", false)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.aceptaTerminos").exists());
	}

	@Test
	void sinNingunDatoSeInformaCadaCampoQueFalta() throws Exception {
		mvc.perform(post("/api/cuentas").contentType(MediaType.APPLICATION_JSON).content("{}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.nombre").exists())
			.andExpect(jsonPath("$.campos.correo").exists())
			.andExpect(jsonPath("$.campos.contrasena").exists())
			.andExpect(jsonPath("$.campos.aceptaTerminos").exists());
	}

	@Test
	void laContrasenaDebeTenerOchoCaracteresConLetrasYNumeros() throws Exception {
		registrar("Ana", "ana@ejemplo.com", "corta1", true).andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.contrasena").exists());
		registrar("Ana", "ana@ejemplo.com", "sinnumeros", true).andExpect(status().isBadRequest());
		registrar("Ana", "ana@ejemplo.com", "12345678", true).andExpect(status().isBadRequest());
	}

	@Test
	void losDatosObligatoriosYElFormatoDelCorreoSeValidan() throws Exception {
		registrar("", "no-es-un-correo", "clave1234", true)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.mensaje").value("Revisá los datos ingresados"))
			.andExpect(jsonPath("$.campos.nombre").value("Ingresá tu nombre"))
			.andExpect(jsonPath("$.campos.correo").value("Ingresá un correo válido"));
	}

	@Test
	void unCorreoYaRegistradoSeInforma() throws Exception {
		registrar("Ana", "ana@ejemplo.com", "clave1234", true).andExpect(status().isCreated());

		registrar("Otra Ana", "ANA@ejemplo.com", "clave5678", true)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.mensaje").value("Ya existe una cuenta con ese correo"));
	}

	@Test
	void seIniciaSesionConCorreoYContrasena() throws Exception {
		registrar("Ana", "ana@ejemplo.com", "clave1234", true);

		iniciarSesion("ana@ejemplo.com", "clave1234")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.token").isNotEmpty());
	}

	@Test
	void conDatosIncorrectosNoSeIniciaSesion() throws Exception {
		registrar("Ana", "ana@ejemplo.com", "clave1234", true);

		iniciarSesion("ana@ejemplo.com", "otra1234")
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.mensaje").value("El correo o la contraseña no son correctos"));
	}

	@Test
	void unaCuentaSuspendidaNoPuedeIniciarSesion() throws Exception {
		registrar("Ana", "ana@ejemplo.com", "clave1234", true);
		ReflectionTestUtils.setField(porCorreo.get("ana@ejemplo.com"), "estado", EstadoCuenta.SUSPENDIDO);

		iniciarSesion("ana@ejemplo.com", "clave1234")
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.mensaje").value("Tu cuenta está suspendida"));
	}

	@Test
	void sinSesionNoSeConsultanLosDatosDeLaCuenta() throws Exception {
		mvc.perform(get("/api/cuentas/yo")).andExpect(status().isUnauthorized());
	}

	@Test
	void alEliminarLaCuentaElTokenDejaDeValerYNoSePuedeVolverAIngresar() throws Exception {
		String token = tokenDe(registrar("Ana", "ana@ejemplo.com", "clave1234", true));

		eliminarCuenta(token, "clave1234").andExpect(status().isNoContent());

		mvc.perform(get("/api/cuentas/yo").header("Authorization", "Bearer " + token)).andExpect(status().isUnauthorized());
		iniciarSesion("ana@ejemplo.com", "clave1234").andExpect(status().isUnauthorized());
	}

	@Test
	void conOtraContrasenaLaCuentaNoSeElimina() throws Exception {
		String token = tokenDe(registrar("Ana", "ana@ejemplo.com", "clave1234", true));

		eliminarCuenta(token, "otra1234")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.contrasena").value("La contraseña no es correcta"));
		iniciarSesion("ana@ejemplo.com", "clave1234").andExpect(status().isOk());
	}

	@Test
	void sinSesionNoSeEliminaNingunaCuenta() throws Exception {
		mvc.perform(delete("/api/cuentas/yo").contentType(MediaType.APPLICATION_JSON).content("{\"contrasena\": \"clave1234\"}"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void unaSolicitudMalFormadaSeRechaza() throws Exception {
		mvc.perform(post("/api/cuentas/sesion").contentType(MediaType.APPLICATION_JSON).content("{"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.mensaje").exists());
	}

	private ResultActions registrar(String nombre, String correo, String contrasena, boolean aceptaTerminos) throws Exception {
		String cuerpo = """
			{"nombre": "%s", "correo": "%s", "contrasena": "%s", "aceptaTerminos": %s}"""
			.formatted(nombre, correo, contrasena, aceptaTerminos);
		return mvc.perform(post("/api/cuentas").contentType(MediaType.APPLICATION_JSON).content(cuerpo));
	}

	private ResultActions eliminarCuenta(String token, String contrasena) throws Exception {
		return mvc.perform(delete("/api/cuentas/yo")
			.header("Authorization", "Bearer " + token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"contrasena\": \"%s\"}".formatted(contrasena)));
	}

	private static String tokenDe(ResultActions respuesta) throws Exception {
		return JsonPath.read(respuesta.andReturn().getResponse().getContentAsString(), "$.token");
	}

	private ResultActions iniciarSesion(String correo, String contrasena) throws Exception {
		String cuerpo = """
			{"correo": "%s", "contrasena": "%s"}""".formatted(correo, contrasena);
		return mvc.perform(post("/api/cuentas/sesion").contentType(MediaType.APPLICATION_JSON).content(cuerpo));
	}
}
