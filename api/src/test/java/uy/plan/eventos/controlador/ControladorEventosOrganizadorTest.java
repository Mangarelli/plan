package uy.plan.eventos.controlador;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static uy.plan.cuentas.UsuariosDePrueba.organizador;
import static uy.plan.cuentas.UsuariosDePrueba.usuario;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import uy.plan.comun.excepciones.GlobalExceptionHandler;
import uy.plan.comun.seguridad.ConfiguracionSeguridad;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;
import uy.plan.cuentas.servicios.ServicioTokens;
import uy.plan.eventos.modelo.Categoria;
import uy.plan.eventos.modelo.Departamento;
import uy.plan.eventos.repositorio.RepositorioCategorias;
import uy.plan.eventos.repositorio.RepositorioDepartamentos;
import uy.plan.eventos.repositorio.RepositorioEventos;
import uy.plan.eventos.servicios.ServicioCatalogos;
import uy.plan.eventos.servicios.ServicioEventos;

/** Recorre por HTTP la publicación de un evento (CU-19) y las listas del formulario, con la seguridad activa. */
@WebMvcTest({ ControladorEventosOrganizador.class, ControladorCatalogos.class })
@Import({ ConfiguracionSeguridad.class, ServicioTokens.class, ServicioEventos.class, ServicioCatalogos.class,
		GlobalExceptionHandler.class, ControladorEventosOrganizadorTest.RelojFijo.class })
class ControladorEventosOrganizadorTest {

	// Las pruebas corren como si fuera el 1 de diciembre de 2026 a las 10:00 en Uruguay
	@TestConfiguration
	static class RelojFijo {
		@Bean
		@Primary
		Clock relojDePrueba() {
			return Clock.fixed(Instant.parse("2026-12-01T13:00:00Z"), ZoneId.of("America/Montevideo"));
		}
	}

	private static final String PUBLICAR = "/api/organizador/eventos";

	@Autowired
	MockMvc mvc;

	@Autowired
	ServicioTokens tokens;

	@MockitoBean
	RepositorioUsuarios usuarios;

	@MockitoBean
	RepositorioEventos eventos;

	@MockitoBean
	RepositorioCategorias categorias;

	@MockitoBean
	RepositorioDepartamentos departamentos;

	private String tokenDeOrganizador;

	@BeforeEach
	void prepararDatos() {
		Usuario ana = organizador(usuario(1, "ana@ejemplo.com", "hash"));
		when(usuarios.findById(1L)).thenReturn(Optional.of(ana));
		tokenDeOrganizador = tokens.emitir(ana);
		when(categorias.findById(1L)).thenReturn(Optional.of(new Categoria(1L, "Música")));
		when(departamentos.findById(10L)).thenReturn(Optional.of(new Departamento(10L, "Montevideo")));
		when(categorias.findAll(any(Sort.class))).thenReturn(List.of(new Categoria(1L, "Música"), new Categoria(12L, "Otros")));
		when(departamentos.findAll(any(Sort.class))).thenReturn(List.of(new Departamento(1L, "Artigas")));
		when(eventos.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
	}

	@Test
	void unOrganizadorPublicaUnEventoQueQuedaActivo() throws Exception {
		publicar(tokenDeOrganizador, evento(1, "2026-12-20T21:00:00", "\"2026-12-20T23:30:00\""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.titulo").value("Noche de jazz"))
			.andExpect(jsonPath("$.categoria").value("Música"))
			.andExpect(jsonPath("$.departamento").value("Montevideo"))
			.andExpect(jsonPath("$.estado").value("ACTIVO"))
			.andExpect(jsonPath("$.gratuito").value(false))
			.andExpect(jsonPath("$.organizador").value("Ana Eventos"))
			.andExpect(jsonPath("$.enlaces[0].descripcion").value("Comprar entradas"));
	}

	@Test
	void losDatosObligatoriosSeInformanCampoPorCampo() throws Exception {
		publicar(tokenDeOrganizador, "{}")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.titulo").exists())
			.andExpect(jsonPath("$.campos.categoriaId").exists())
			.andExpect(jsonPath("$.campos.departamentoId").exists())
			.andExpect(jsonPath("$.campos.fechaInicio").exists())
			.andExpect(jsonPath("$.campos.latitud").exists());
	}

	@Test
	void unaFechaDeInicioPasadaSeRechaza() throws Exception {
		publicar(tokenDeOrganizador, evento(1, "2026-11-30T21:00:00", "null"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.fechaInicio").value("La fecha de inicio ya pasó"));
	}

	@Test
	void unaCategoriaInexistenteSeRechaza() throws Exception {
		publicar(tokenDeOrganizador, evento(99, "2026-12-20T21:00:00", "null"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.categoriaId").exists());
	}

	@Test
	void unUsuarioSinPerfilDeOrganizadorNoPuedePublicar() throws Exception {
		Usuario luis = usuario(2, "luis@ejemplo.com", "hash");
		when(usuarios.findById(2L)).thenReturn(Optional.of(luis));

		publicar(tokens.emitir(luis), evento(1, "2026-12-20T21:00:00", "null"))
			.andExpect(status().isForbidden());
	}

	@Test
	void lasCategoriasYLosDepartamentosSonPublicos() throws Exception {
		mvc.perform(get("/api/categorias"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].nombre").value("Música"))
			.andExpect(jsonPath("$[1].nombre").value("Otros"));
		mvc.perform(get("/api/departamentos"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].nombre").value("Artigas"));
	}

	private ResultActions publicar(String token, String cuerpo) throws Exception {
		return mvc.perform(post(PUBLICAR).header("Authorization", "Bearer " + token)
			.contentType(MediaType.APPLICATION_JSON).content(cuerpo));
	}

	// fin va con comillas si es una fecha, o null
	private static String evento(long categoriaId, String inicio, String fin) {
		return """
			{"titulo": "Noche de jazz", "descripcion": "Al aire libre", "categoriaId": %d, "departamentoId": 10,
			 "fechaInicio": "%s", "fechaFin": %s, "precio": 300, "direccion": "Anfiteatro",
			 "latitud": -34.9011, "longitud": -56.1645,
			 "enlaces": [{"url": "https://entradas.ejemplo.com", "descripcion": "Comprar entradas"}]}"""
			.formatted(categoriaId, inicio, fin);
	}
}
