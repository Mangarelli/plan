package uy.plan.eventos.controlador;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static uy.plan.comun.imagenes.ImagenesDePrueba.imagen;
import static uy.plan.cuentas.UsuariosDePrueba.organizador;
import static uy.plan.cuentas.UsuariosDePrueba.usuario;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import uy.plan.comun.almacenamiento.AlmacenamientoDeArchivos;
import uy.plan.comun.excepciones.GlobalExceptionHandler;
import uy.plan.comun.imagenes.OptimizadorDeImagenes;
import uy.plan.comun.seguridad.ConfiguracionSeguridad;
import uy.plan.cuentas.modelo.PerfilOrganizador;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;
import uy.plan.cuentas.servicios.ServicioTokens;
import uy.plan.eventos.modelo.Categoria;
import uy.plan.eventos.modelo.Departamento;
import uy.plan.eventos.modelo.EstadoEvento;
import uy.plan.eventos.modelo.Evento;
import uy.plan.eventos.repositorio.RepositorioCategorias;
import uy.plan.eventos.repositorio.RepositorioDepartamentos;
import uy.plan.eventos.repositorio.RepositorioEventos;
import uy.plan.eventos.servicios.ServicioCatalogos;
import uy.plan.eventos.servicios.ServicioEventos;

/**
 * Recorre por HTTP la publicación (CU-19), la edición (CU-21), la inactivación (CU-22) y la eliminación (CU-23) de un
 * evento, y las listas del formulario.
 */
@WebMvcTest({ ControladorEventosOrganizador.class, ControladorCatalogos.class })
@Import({ ConfiguracionSeguridad.class, ServicioTokens.class, ServicioEventos.class, ServicioCatalogos.class,
		GlobalExceptionHandler.class, OptimizadorDeImagenes.class, ControladorEventosOrganizadorTest.RelojFijo.class })
class ControladorEventosOrganizadorTest {

	// Las reglas de los eventos se prueban como si fuera el 1 de diciembre de 2026 a las 10:00 en Uruguay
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

	// Los tokens se emiten con la hora real, porque su vencimiento se controla con la hora real
	private ServicioTokens tokens;

	@Autowired
	JwtEncoder codificador;

	@MockitoBean
	RepositorioUsuarios usuarios;

	@MockitoBean
	RepositorioEventos eventos;

	@MockitoBean
	RepositorioCategorias categorias;

	@MockitoBean
	RepositorioDepartamentos departamentos;

	@MockitoBean
	AlmacenamientoDeArchivos almacenamiento;

	private String tokenDeOrganizador;

	@BeforeEach
	void prepararDatos() {
		tokens = new ServicioTokens(codificador, Clock.systemUTC());
		Usuario ana = organizador(usuario(1, "ana@ejemplo.com", "hash"));
		when(usuarios.findById(1L)).thenReturn(Optional.of(ana));
		tokenDeOrganizador = tokens.emitir(ana);
		when(categorias.findById(1L)).thenReturn(Optional.of(new Categoria(1L, "Música")));
		when(departamentos.findById(10L)).thenReturn(Optional.of(new Departamento(10L, "Montevideo")));
		when(categorias.findAll(any(Sort.class))).thenReturn(List.of(new Categoria(1L, "Música"), new Categoria(12L, "Otros")));
		when(departamentos.findAll(any(Sort.class))).thenReturn(List.of(new Departamento(1L, "Artigas")));
		when(eventos.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
		AtomicInteger numero = new AtomicInteger();
		when(almacenamiento.guardar(any(), anyString())).thenAnswer(i -> "/archivos/imagen-" + numero.incrementAndGet() + ".jpg");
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
			.andExpect(jsonPath("$.portada").doesNotExist())
			.andExpect(jsonPath("$.enlaces[0].descripcion").value("Comprar entradas"));
	}

	@Test
	void seLePuedenCargarUnaPortadaYUnaGaleria() throws Exception {
		publicar(tokenDeOrganizador, evento(1, "2026-12-20T21:00:00", "null"),
				archivo("portada", imagen(2000, 1500, "jpg")), archivo("galeria", imagen(800, 600, "png")),
				archivo("galeria", imagen(800, 600, "jpg")))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.portada").value("/archivos/imagen-1.jpg"))
			.andExpect(jsonPath("$.galeria.length()").value(2));
	}

	@Test
	void masDeCuatroImagenesEnLaGaleriaSeRechazanSinGuardarNada() throws Exception {
		MockMultipartFile[] galeria = new MockMultipartFile[5];
		for (int i = 0; i < galeria.length; i++) {
			galeria[i] = archivo("galeria", imagen(100, 100, "jpg"));
		}

		publicar(tokenDeOrganizador, evento(1, "2026-12-20T21:00:00", "null"), galeria)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.galeria").value("Podés cargar hasta 4 imágenes en la galería"));
		verify(almacenamiento, never()).guardar(any(), anyString());
	}

	@Test
	void unArchivoQueNoEsImagenSeRechazaEnSuCampo() throws Exception {
		publicar(tokenDeOrganizador, evento(1, "2026-12-20T21:00:00", "null"),
				archivo("portada", "no es una imagen".getBytes(StandardCharsets.UTF_8)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.portada").value("La imagen tiene que ser JPG o PNG"));
		verify(eventos, never()).save(any());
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
	void elOrganizadorVeSusEventosConSuEstadoActual() throws Exception {
		PerfilOrganizador perfil = usuarios.findById(1L).orElseThrow().getPerfilOrganizador();
		LocalDateTime ahora = LocalDateTime.of(2026, 12, 1, 10, 0);
		Evento proximo = new Evento(perfil, new Categoria(1L, "Música"), new Departamento(10L, "Montevideo"), "Jazz",
			null, ahora.plusDays(5), null, null, null, new BigDecimal("-34.9"), new BigDecimal("-56.16"), ahora.minusDays(30));
		Evento pasado = new Evento(perfil, new Categoria(1L, "Música"), new Departamento(10L, "Montevideo"), "Feria",
			null, ahora.minusDays(10), null, null, null, new BigDecimal("-34.9"), new BigDecimal("-56.16"), ahora.minusDays(30));
		when(eventos.findByOrganizadorUsuarioIdOrderByFechaInicioDesc(1L)).thenReturn(List.of(proximo, pasado));

		mvc.perform(get(PUBLICAR).header("Authorization", "Bearer " + tokenDeOrganizador))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].titulo").value("Jazz"))
			.andExpect(jsonPath("$[0].estado").value("ACTIVO"))
			.andExpect(jsonPath("$[0].editable").value(true))
			.andExpect(jsonPath("$[1].estado").value("FINALIZADO"))
			.andExpect(jsonPath("$[1].editable").value(false));
	}

	@Test
	void elOrganizadorPideLosDatosDeSuEventoParaEditarlo() throws Exception {
		guardado(1L);

		mvc.perform(get(PUBLICAR + "/5").header("Authorization", "Bearer " + tokenDeOrganizador))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.titulo").value("Jazz"))
			.andExpect(jsonPath("$.categoriaId").value(1))
			.andExpect(jsonPath("$.departamentoId").value(10))
			.andExpect(jsonPath("$.portada").value("/archivos/portada.jpg"));
	}

	@Test
	void alEditarSeCambianLosDatosLosEnlacesYLasImagenes() throws Exception {
		Evento evento = guardado(1L);
		evento.agregarEnlace("https://viejo.ejemplo.com", null);

		editar(tokenDeOrganizador, evento(1, "2026-12-22T21:00:00", "null"), "[\"/archivos/galeria.jpg\"]",
				archivo("portada", imagen(800, 600, "jpg")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.titulo").value("Noche de jazz"))
			.andExpect(jsonPath("$.fechaInicio").value("2026-12-22T21:00:00"))
			.andExpect(jsonPath("$.enlaces.length()").value(1))
			.andExpect(jsonPath("$.enlaces[0].url").value("https://entradas.ejemplo.com"))
			.andExpect(jsonPath("$.portada").value("/archivos/imagen-1.jpg"))
			.andExpect(jsonPath("$.galeria[0]").value("/archivos/galeria.jpg"));
		verify(almacenamiento).eliminarAlConfirmar("/archivos/portada.jpg");
		verify(almacenamiento, never()).eliminarAlConfirmar("/archivos/galeria.jpg");
	}

	@Test
	void lasImagenesConservadasCuentanParaElMaximoDeLaGaleria() throws Exception {
		guardado(1L);
		MockMultipartFile[] nuevas = new MockMultipartFile[4];
		for (int i = 0; i < nuevas.length; i++) {
			nuevas[i] = archivo("galeria", imagen(100, 100, "jpg"));
		}

		editar(tokenDeOrganizador, evento(1, "2026-12-22T21:00:00", "null"), "[\"/archivos/galeria.jpg\"]", nuevas)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.galeria").exists());
		verify(almacenamiento, never()).guardar(any(), anyString());
	}

	@Test
	void unEventoDeOtroOrganizadorNoSePuedeVerNiEditar() throws Exception {
		Evento ajeno = guardado(3L);

		mvc.perform(get(PUBLICAR + "/5").header("Authorization", "Bearer " + tokenDeOrganizador))
			.andExpect(status().isNotFound());
		editar(tokenDeOrganizador, evento(1, "2026-12-22T21:00:00", "null"), "[]")
			.andExpect(status().isNotFound());
		assertThat(ajeno.getTitulo()).isEqualTo("Jazz");
	}

	@Test
	void unEventoFinalizadoNoSePuedeEditar() throws Exception {
		ReflectionTestUtils.setField(guardado(1L), "estado", EstadoEvento.FINALIZADO);

		mvc.perform(get(PUBLICAR + "/5").header("Authorization", "Bearer " + tokenDeOrganizador))
			.andExpect(status().isBadRequest());
		editar(tokenDeOrganizador, evento(1, "2026-12-22T21:00:00", "null"), "[]")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.mensaje").value("Solo se pueden editar los eventos activos o inactivos que no hayan terminado"));
	}

	@Test
	void sinIndicarLasImagenesConservadasNoSeEdita() throws Exception {
		Evento evento = guardado(1L);

		enviar(multipart(HttpMethod.PUT, PUBLICAR + "/5"), tokenDeOrganizador, evento(1, "2026-12-22T21:00:00", "null"))
			.andExpect(status().isBadRequest());
		assertThat(evento.getPortada()).isEqualTo("/archivos/portada.jpg");
	}

	@Test
	void elOrganizadorInactivaYReactivaSuEvento() throws Exception {
		Evento evento = guardado(1L);

		cambiarEstado("inactivar")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.titulo").value("Jazz"))
			.andExpect(jsonPath("$.estado").value("INACTIVO"));
		assertThat(evento.getEstado()).isEqualTo(EstadoEvento.INACTIVO);

		cambiarEstado("reactivar")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estado").value("ACTIVO"));
		assertThat(evento.getEstado()).isEqualTo(EstadoEvento.ACTIVO);
	}

	@Test
	void unEventoOcultoPorElAdministradorNoSePuedeReactivar() throws Exception {
		Evento evento = guardado(1L);
		ReflectionTestUtils.setField(evento, "estado", EstadoEvento.OCULTO);

		cambiarEstado("reactivar")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.mensaje").value("Solo se pueden reactivar los eventos inactivos que no hayan terminado"));
		assertThat(evento.getEstado()).isEqualTo(EstadoEvento.OCULTO);
	}

	@Test
	void unEventoDeOtroOrganizadorNoSePuedeInactivar() throws Exception {
		Evento ajeno = guardado(3L);

		cambiarEstado("inactivar").andExpect(status().isNotFound());
		assertThat(ajeno.getEstado()).isEqualTo(EstadoEvento.ACTIVO);
	}

	@Test
	void alEliminarUnEventoSeBorranTambienSusImagenes() throws Exception {
		Evento evento = guardado(1L);

		eliminar(tokenDeOrganizador).andExpect(status().isNoContent());
		verify(eventos).delete(evento);
		verify(almacenamiento).eliminarAlConfirmar("/archivos/portada.jpg");
		verify(almacenamiento).eliminarAlConfirmar("/archivos/galeria.jpg");
	}

	@Test
	void unEventoSePuedeEliminarEnCualquierEstado() throws Exception {
		Evento evento = guardado(1L);

		for (EstadoEvento estado : EstadoEvento.values()) {
			ReflectionTestUtils.setField(evento, "estado", estado);
			eliminar(tokenDeOrganizador).andExpect(status().isNoContent());
		}
		verify(eventos, times(EstadoEvento.values().length)).delete(evento);
	}

	@Test
	void unEventoDeOtroOrganizadorNoSePuedeEliminar() throws Exception {
		guardado(3L);

		eliminar(tokenDeOrganizador)
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.mensaje").value("El evento no existe"));
		verify(eventos, never()).delete(any());
		verify(almacenamiento, never()).eliminarAlConfirmar(anyString());
	}

	@Test
	void unUsuarioSinPerfilDeOrganizadorNoVeElPanel() throws Exception {
		Usuario luis = usuario(2, "luis@ejemplo.com", "hash");
		when(usuarios.findById(2L)).thenReturn(Optional.of(luis));

		mvc.perform(get(PUBLICAR).header("Authorization", "Bearer " + tokens.emitir(luis)))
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

	// Como lo envía la aplicación web: los datos en JSON en la parte "datos" y las imágenes como archivos
	private ResultActions publicar(String token, String datos, MockMultipartFile... imagenes) throws Exception {
		return enviar(multipart(PUBLICAR), token, datos, imagenes);
	}

	private ResultActions cambiarEstado(String accion) throws Exception {
		return mvc.perform(post(PUBLICAR + "/5/" + accion).header("Authorization", "Bearer " + tokenDeOrganizador));
	}

	private ResultActions eliminar(String token) throws Exception {
		return mvc.perform(delete(PUBLICAR + "/5").header("Authorization", "Bearer " + token));
	}

	// Al editar se agrega la parte "conservadas", con las imágenes que quedan
	private ResultActions editar(String token, String datos, String conservadas, MockMultipartFile... imagenes) throws Exception {
		MockMultipartHttpServletRequestBuilder solicitud = multipart(HttpMethod.PUT, PUBLICAR + "/5");
		solicitud.file(new MockMultipartFile("conservadas", "", MediaType.APPLICATION_JSON_VALUE,
			conservadas.getBytes(StandardCharsets.UTF_8)));
		return enviar(solicitud, token, datos, imagenes);
	}

	private ResultActions enviar(MockMultipartHttpServletRequestBuilder solicitud, String token, String datos,
			MockMultipartFile... imagenes) throws Exception {
		solicitud.file(new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE, datos.getBytes(StandardCharsets.UTF_8)));
		for (MockMultipartFile imagen : imagenes) {
			solicitud.file(imagen);
		}
		return mvc.perform(solicitud.header("Authorization", "Bearer " + token));
	}

	// Un evento ya publicado, con id 5, una portada y una imagen en la galería
	private Evento guardado(long usuarioId) {
		LocalDateTime ahora = LocalDateTime.of(2026, 12, 1, 10, 0);
		PerfilOrganizador perfil = organizador(usuario(usuarioId, "organizador@ejemplo.com", "hash")).getPerfilOrganizador();
		Evento evento = new Evento(perfil, new Categoria(1L, "Música"), new Departamento(10L, "Montevideo"), "Jazz",
			null, ahora.plusDays(5), null, null, null, new BigDecimal("-34.9"), new BigDecimal("-56.16"), ahora);
		evento.ponerPortada("/archivos/portada.jpg");
		evento.agregarImagenDeGaleria("/archivos/galeria.jpg");
		when(eventos.findById(5L)).thenReturn(Optional.of(evento));
		return evento;
	}

	private static MockMultipartFile archivo(String parte, byte[] contenido) {
		return new MockMultipartFile(parte, "imagen", "application/octet-stream", contenido);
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
