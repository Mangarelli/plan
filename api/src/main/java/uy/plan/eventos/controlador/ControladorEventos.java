package uy.plan.eventos.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import uy.plan.eventos.dto.EventoResumenDto;
import uy.plan.eventos.servicios.ServicioConsultaDeEventos;

/** Consulta pública de eventos, sin necesidad de cuenta (RF-14). */
@RestController
@RequestMapping("/api/eventos")
public class ControladorEventos {

	private final ServicioConsultaDeEventos servicioConsulta;

	public ControladorEventos(ServicioConsultaDeEventos servicioConsulta) {
		this.servicioConsulta = servicioConsulta;
	}

	// CU-01 Consultar eventos del departamento
	@GetMapping
	public List<EventoResumenDto> listar(@RequestParam Long departamentoId) {
		return servicioConsulta.listarDelDepartamento(departamentoId);
	}
}
