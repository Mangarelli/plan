package uy.plan.eventos.servicios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static uy.plan.cuentas.UsuariosDePrueba.organizador;
import static uy.plan.cuentas.UsuariosDePrueba.usuario;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import uy.plan.eventos.modelo.Categoria;
import uy.plan.eventos.modelo.Departamento;
import uy.plan.eventos.modelo.EstadoEvento;
import uy.plan.eventos.modelo.Evento;
import uy.plan.eventos.repositorio.RepositorioEventos;

/** La tarea programada finaliza los eventos que ya terminaron, sin importar en qué estado estaban (CU-35). */
class FinalizacionDeEventosVencidosTest {

	private static final ZoneId URUGUAY = ZoneId.of("America/Montevideo");
	private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 1, 10, 0);

	private final RepositorioEventos eventos = mock(RepositorioEventos.class);
	private final Clock reloj = Clock.fixed(AHORA.atZone(URUGUAY).toInstant(), URUGUAY);
	private final FinalizacionDeEventosVencidos tarea = new FinalizacionDeEventosVencidos(eventos, reloj);

	@Test
	void finalizaLosEventosTerminadosActivosInactivosYOcultos() {
		Evento activo = eventoDeAyer(EstadoEvento.ACTIVO);
		Evento inactivo = eventoDeAyer(EstadoEvento.INACTIVO);
		Evento oculto = eventoDeAyer(EstadoEvento.OCULTO);
		when(eventos.terminadosSinFinalizar(AHORA, AHORA.toLocalDate().atStartOfDay()))
			.thenReturn(List.of(activo, inactivo, oculto));

		tarea.finalizarVencidos();

		assertThat(activo.getEstado()).isEqualTo(EstadoEvento.FINALIZADO);
		assertThat(inactivo.getEstado()).isEqualTo(EstadoEvento.FINALIZADO);
		assertThat(oculto.getEstado()).isEqualTo(EstadoEvento.FINALIZADO);
	}

	private static Evento eventoDeAyer(EstadoEvento estado) {
		LocalDateTime inicio = AHORA.minusDays(1);
		Evento evento = new Evento(organizador(usuario(1, "ana@ejemplo.com", "hash")).getPerfilOrganizador(),
			new Categoria(1L, "Música"), new Departamento(10L, "Montevideo"), "Jazz", null, inicio,
			inicio.plusHours(2), null, null, new BigDecimal("-34.9011"), new BigDecimal("-56.1645"), inicio.minusDays(5));
		ReflectionTestUtils.setField(evento, "estado", estado);
		return evento;
	}
}
