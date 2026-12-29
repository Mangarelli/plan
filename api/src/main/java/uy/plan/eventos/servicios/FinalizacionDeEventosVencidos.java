package uy.plan.eventos.servicios;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import uy.plan.eventos.modelo.Evento;
import uy.plan.eventos.repositorio.RepositorioEventos;

/**
 * Tarea programada que pasa a finalizado los eventos que ya terminaron (CU-35, RF-67). No depende de ningún usuario:
 * se ejecuta al iniciar el servidor y después una vez por hora (RNF-17).
 */
@Component
public class FinalizacionDeEventosVencidos {

	private static final Logger REGISTRO = LoggerFactory.getLogger(FinalizacionDeEventosVencidos.class);

	private final RepositorioEventos eventos;
	private final Clock reloj;

	public FinalizacionDeEventosVencidos(RepositorioEventos eventos, Clock reloj) {
		this.eventos = eventos;
		this.reloj = reloj;
	}

	@Scheduled(fixedRate = 1, timeUnit = TimeUnit.HOURS)
	@Transactional
	public void finalizarVencidos() {
		// 1. Traer solo los eventos que ya terminaron y todavía no están finalizados
		LocalDateTime ahora = LocalDateTime.now(reloj);
		List<Evento> terminados = eventos.terminadosSinFinalizar(ahora, ahora.toLocalDate().atStartOfDay());

		// 2. Cada evento cambia su propio estado (Experto); los cambios se guardan al terminar la transacción
		for (Evento evento : terminados) {
			evento.finalizarSiTermino(ahora);
		}

		// 3. Dejar constancia en el registro del servidor
		if (!terminados.isEmpty()) {
			REGISTRO.info("Eventos finalizados por haber terminado: {}", terminados.size());
		}
	}
}
