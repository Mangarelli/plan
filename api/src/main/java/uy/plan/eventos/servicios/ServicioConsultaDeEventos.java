package uy.plan.eventos.servicios;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import uy.plan.comun.excepciones.DatoInvalidoException;
import uy.plan.comun.excepciones.NoEncontradoException;
import uy.plan.eventos.dto.EventoDto;
import uy.plan.eventos.dto.EventoResumenDto;
import uy.plan.eventos.modelo.Evento;
import uy.plan.eventos.repositorio.RepositorioDepartamentos;
import uy.plan.eventos.repositorio.RepositorioEventos;

/**
 * Lo que ve cualquier visitante, sin necesidad de cuenta: el listado de eventos de un departamento (CU-01) y la
 * ficha de cada evento (CU-03).
 * <p>
 * Pendiente para casos de uso posteriores: los destacados primero (RF-15), con CU-25, y el orden que combina la fecha
 * con la cantidad de "me gusta" (RF-16), con CU-11. Por ahora el orden es por la cercanía de la fecha.
 */
@Service
public class ServicioConsultaDeEventos {

	private final RepositorioEventos eventos;
	private final RepositorioDepartamentos departamentos;
	private final Clock reloj;

	public ServicioConsultaDeEventos(RepositorioEventos eventos, RepositorioDepartamentos departamentos, Clock reloj) {
		this.eventos = eventos;
		this.departamentos = departamentos;
		this.reloj = reloj;
	}

	@Transactional(readOnly = true)
	public List<EventoResumenDto> listarDelDepartamento(Long departamentoId) {
		// 1. Validar el departamento elegido (RF-13)
		if (!departamentos.existsById(departamentoId)) {
			throw new DatoInvalidoException("departamentoId", "Elegí un departamento de la lista");
		}

		// 2. Traer los eventos del departamento que todavía no terminaron, ordenados por fecha
		LocalDateTime ahora = LocalDateTime.now(reloj);
		List<Evento> candidatos = eventos.noTerminadosDelDepartamento(departamentoId, ahora, ahora.toLocalDate().atStartOfDay());

		// 3. Quedarse con los que se muestran al público: cada evento lo decide según su estado (Experto, Estado)
		List<EventoResumenDto> listado = new ArrayList<>();
		for (Evento evento : candidatos) {
			if (evento.seMuestraEnElListado(ahora)) {
				listado.add(new EventoResumenDto(evento));
			}
		}
		return listado;
	}

	@Transactional(readOnly = true)
	public EventoDto ficha(Long eventoId) {
		// La ficha solo se muestra si el estado del evento lo permite: un evento oculto o inactivo no está disponible
		Evento evento = eventos.findById(eventoId).orElse(null);
		if (evento == null || !evento.esVisibleAlPublico()) {
			throw new NoEncontradoException("El evento no existe o ya no está disponible");
		}
		return new EventoDto(evento);
	}
}
