package uy.plan.eventos.controlador;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static uy.plan.cuentas.UsuariosDePrueba.organizador;
import static uy.plan.cuentas.UsuariosDePrueba.usuario;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import uy.plan.comun.excepciones.GlobalExceptionHandler;
import uy.plan.comun.seguridad.ConfiguracionSeguridad;
import uy.plan.cuentas.modelo.PerfilOrganizador;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;
import uy.plan.cuentas.servicios.ServicioTokens;
import uy.plan.eventos.modelo.Categoria;
import uy.plan.eventos.modelo.Departamento;
import uy.plan.eventos.modelo.EstadoEvento;
import uy.plan.eventos.modelo.Evento;
import uy.plan.eventos.repositorio.RepositorioDepartamentos;
import uy.plan.eventos.repositorio.RepositorioEventos;
import uy.plan.eventos.servicios.ServicioConsultaDeEventos;

/**
 * El listado de eventos de un departamento (CU-01) y la ficha de un evento (CU-03): públicos y solo con los eventos
 * que se muestran al público.
 */
@WebMvcTest(ControladorEventos.class)
@Import({ ConfiguracionSeguridad.class, ServicioTokens.class, ServicioConsultaDeEventos.class,
		GlobalExceptionHandler.class, ControladorEventosTest.RelojFijo.class })
class ControladorEventosTest {

	// 1 de diciembre de 2026 a las 10:00 en Uruguay
	private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 1, 10, 0);

	@TestConfiguration
	static class RelojFijo {
		@Bean
		@Primary
		Clock relojDePrueba() {
			return Clock.fixed(Instant.parse("2026-12-01T13:00:00Z"), ZoneId.of("America/Montevideo"));
		}
	}

	@Autowired
	MockMvc mvc;

	@MockitoBean
	RepositorioUsuarios usuarios;

	@MockitoBean
	RepositorioEventos eventos;

	@MockitoBean
	RepositorioDepartamentos departamentos;

	private final PerfilOrganizador perfil = organizador(usuario(1, "ana@ejemplo.com", "hash")).getPerfilOrganizador();
	private final Categoria musica = new Categoria(1L, "Música");
	private final Departamento montevideo = new Departamento(10L, "Montevideo");

	@Test
	void cualquieraVeLosEventosDelDepartamentoSinIniciarSesion() throws Exception {
		Evento jazz = evento(1L, "Noche de jazz", AHORA.plusDays(2), new BigDecimal("300"));
		Evento feria = evento(2L, "Feria de artesanos", AHORA.plusDays(5), null);
		when(departamentos.existsById(10L)).thenReturn(true);
		when(eventos.noTerminadosDelDepartamento(eq(10L), any(), any())).thenReturn(List.of(jazz, feria));

		mvc.perform(get("/api/eventos").param("departamentoId", "10"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[0].titulo").value("Noche de jazz"))
			.andExpect(jsonPath("$[0].categoria").value("Música"))
			.andExpect(jsonPath("$[0].gratuito").value(false))
			.andExpect(jsonPath("$[1].titulo").value("Feria de artesanos"))
			.andExpect(jsonPath("$[1].gratuito").value(true));
	}

	@Test
	void losEventosQueNoSeMuestranAlPublicoNoAparecen() throws Exception {
		Evento visible = evento(1L, "Noche de jazz", AHORA.plusDays(2), null);
		Evento oculto = evento(2L, "Evento oculto", AHORA.plusDays(3), null);
		ReflectionTestUtils.setField(oculto, "estado", EstadoEvento.OCULTO);
		when(departamentos.existsById(10L)).thenReturn(true);
		when(eventos.noTerminadosDelDepartamento(eq(10L), any(), any())).thenReturn(List.of(visible, oculto));

		mvc.perform(get("/api/eventos").param("departamentoId", "10"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].titulo").value("Noche de jazz"));
	}

	@Test
	void unDepartamentoInexistenteSeRechaza() throws Exception {
		mvc.perform(get("/api/eventos").param("departamentoId", "99"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos.departamentoId").exists());
	}

	@Test
	void sinDepartamentoLaSolicitudSeRechaza() throws Exception {
		mvc.perform(get("/api/eventos"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.mensaje").exists());
	}

	@Test
	void cualquieraVeLaFichaDeUnEventoConSusImagenesYEnlaces() throws Exception {
		Evento jazz = evento(1L, "Noche de jazz", AHORA.plusDays(2), new BigDecimal("300"));
		jazz.ponerPortada("/archivos/portada.jpg");
		jazz.agregarImagenDeGaleria("/archivos/galeria.jpg");
		jazz.agregarEnlace("https://entradas.ejemplo.com", "Comprar entradas");
		when(eventos.findById(1L)).thenReturn(Optional.of(jazz));

		mvc.perform(get("/api/eventos/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.titulo").value("Noche de jazz"))
			.andExpect(jsonPath("$.departamento").value("Montevideo"))
			.andExpect(jsonPath("$.organizador").value("Ana Eventos"))
			.andExpect(jsonPath("$.portada").value("/archivos/portada.jpg"))
			.andExpect(jsonPath("$.galeria[0]").value("/archivos/galeria.jpg"))
			.andExpect(jsonPath("$.enlaces[0].descripcion").value("Comprar entradas"))
			.andExpect(jsonPath("$.latitud").exists());
	}

	@Test
	void laFichaDeUnEventoQueNoSeMuestraAlPublicoNoEstaDisponible() throws Exception {
		Evento oculto = evento(2L, "Evento oculto", AHORA.plusDays(2), null);
		ReflectionTestUtils.setField(oculto, "estado", EstadoEvento.OCULTO);
		when(eventos.findById(2L)).thenReturn(Optional.of(oculto));

		mvc.perform(get("/api/eventos/2")).andExpect(status().isNotFound());
		mvc.perform(get("/api/eventos/99")).andExpect(status().isNotFound());
	}

	// Los eventos se crean "antes" de AHORA, para que su fecha de inicio sea futura
	private Evento evento(Long id, String titulo, LocalDateTime inicio, BigDecimal precio) {
		Evento evento = new Evento(perfil, musica, montevideo, titulo, null, inicio, null, precio, null,
			new BigDecimal("-34.9011"), new BigDecimal("-56.1645"), AHORA);
		ReflectionTestUtils.setField(evento, "id", id);
		return evento;
	}
}
