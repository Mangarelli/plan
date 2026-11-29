package uy.plan.cuentas.controlador;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static uy.plan.comun.imagenes.ImagenesDePrueba.imagen;
import static uy.plan.cuentas.UsuariosDePrueba.conRol;
import static uy.plan.cuentas.UsuariosDePrueba.usuario;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import uy.plan.comun.almacenamiento.AlmacenamientoDeArchivos;
import uy.plan.comun.excepciones.GlobalExceptionHandler;
import uy.plan.comun.imagenes.OptimizadorDeImagenes;
import uy.plan.comun.seguridad.ConfiguracionSeguridad;
import uy.plan.cuentas.modelo.Rol;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;
import uy.plan.cuentas.servicios.ServicioPerfilOrganizador;
import uy.plan.cuentas.servicios.ServicioTokens;

/** Recorre por HTTP la activación y la edición del perfil de organizador (CU-18) con la seguridad activa. */
@WebMvcTest(ControladorPerfilOrganizador.class)
@Import({ ConfiguracionSeguridad.class, ServicioTokens.class, ServicioPerfilOrganizador.class, GlobalExceptionHandler.class,
		OptimizadorDeImagenes.class })
class ControladorPerfilOrganizadorTest {

	private static final String ACTIVAR = "/api/cuentas/perfil-organizador";
	private static final String PERFIL = "/api/organizador/perfil";

	@Autowired
	MockMvc mvc;

	@Autowired
	ServicioTokens tokens;

	@MockitoBean
	AlmacenamientoDeArchivos almacenamiento;

	@MockitoBean
	RepositorioUsuarios usuarios;

	private Usuario ana;
	private String token;

	@BeforeEach
	void prepararUsuario() {
		ana = existente(usuario(1, "ana@ejemplo.com", "hash"));
		token = tokens.emitir(ana);
		when(usuarios.saveAndFlush(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
	}

	@Test
	void alActivarElPerfilElUsuarioPasaASerOrganizador() throws Exception {
		pedir(post(ACTIVAR), token, activacion("Ana Eventos", "099 123 456", true))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.nombrePublico").value("Ana Eventos"))
			.andExpect(jsonPath("$.whatsapp").value("099 123 456"));

		// Con el mismo token, ya tiene acceso a las rutas de organizador
		pedir(get(PERFIL), token, null)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.nombrePublico").value("Ana Eventos"));
	}

	@Test
	void sinAceptarLasNormasNoSeActiva() throws Exception {
		pedir(post(ACTIVAR), token, activacion("Ana Eventos", "099 123 456", false))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.aceptaNormas").exists());
	}

	@Test
	void unWhatsappInvalidoSeInformaEnSuCampo() throws Exception {
		pedir(post(ACTIVAR), token, activacion("Ana Eventos", "2900 1234", true))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.whatsapp").value("Ingresá un celular uruguayo, por ejemplo 099 123 456"));
	}

	@Test
	void noSePuedeActivarDosVeces() throws Exception {
		pedir(post(ACTIVAR), token, activacion("Ana Eventos", "099 123 456", true)).andExpect(status().isCreated());

		pedir(post(ACTIVAR), token, activacion("Otra", "099 123 456", true))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.mensaje").value("Ya tenés el perfil de organizador activado"));
	}

	@Test
	void unAdministradorNoPuedeActivarlo() throws Exception {
		Usuario admin = existente(conRol(usuario(2, "admin@ejemplo.com", "hash"), Rol.ADMINISTRADOR));

		pedir(post(ACTIVAR), tokens.emitir(admin), activacion("Admin", "099 123 456", true))
			.andExpect(status().isForbidden());
	}

	@Test
	void elOrganizadorCambiaSuFotoYSeBorraLaAnterior() throws Exception {
		pedir(post(ACTIVAR), token, activacion("Ana Eventos", "099 123 456", true));
		when(almacenamiento.guardar(any(), anyString())).thenReturn("/archivos/foto-1.jpg", "/archivos/foto-2.jpg");

		subirFoto().andExpect(status().isOk()).andExpect(jsonPath("$.fotoUrl").value("/archivos/foto-1.jpg"));
		subirFoto().andExpect(status().isOk()).andExpect(jsonPath("$.fotoUrl").value("/archivos/foto-2.jpg"));

		verify(almacenamiento).eliminarAlConfirmar("/archivos/foto-1.jpg");
	}

	@Test
	void sinPerfilNoSeAccedeALasRutasDeOrganizador() throws Exception {
		pedir(get(PERFIL), token, null).andExpect(status().isForbidden());
	}

	@Test
	void sinSesionNoSeActiva() throws Exception {
		mvc.perform(post(ACTIVAR).contentType(MediaType.APPLICATION_JSON).content(activacion("Ana", "099 123 456", true)))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void elOrganizadorEditaSuPerfil() throws Exception {
		pedir(post(ACTIVAR), token, activacion("Ana Eventos", "099 123 456", true));

		String edicion = """
			{"nombrePublico": "Ana Producciones", "descripcion": "Teatro y música en Salto", "whatsapp": "+598 98 765 432"}""";
		pedir(put(PERFIL), token, edicion)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.nombrePublico").value("Ana Producciones"))
			.andExpect(jsonPath("$.descripcion").value("Teatro y música en Salto"))
			.andExpect(jsonPath("$.whatsapp").value("098 765 432"));
	}

	private ResultActions pedir(MockHttpServletRequestBuilder solicitud, String token, String cuerpo) throws Exception {
		solicitud.header("Authorization", "Bearer " + token);
		if (cuerpo != null) {
			solicitud.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
		}
		return mvc.perform(solicitud);
	}

	private ResultActions subirFoto() throws Exception {
		MockMultipartHttpServletRequestBuilder solicitud = multipart(HttpMethod.PUT, PERFIL + "/foto");
		solicitud.file(new MockMultipartFile("foto", "foto.jpg", "image/jpeg", imagen(1200, 900, "jpg")));
		return mvc.perform(solicitud.header("Authorization", "Bearer " + token));
	}

	private Usuario existente(Usuario usuario) {
		when(usuarios.findById(usuario.getId())).thenReturn(Optional.of(usuario));
		return usuario;
	}

	private static String activacion(String nombrePublico, String whatsapp, boolean aceptaNormas) {
		return """
			{"nombrePublico": "%s", "whatsapp": "%s", "aceptaNormas": %s}""".formatted(nombrePublico, whatsapp, aceptaNormas);
	}
}
