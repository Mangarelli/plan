package uy.plan.comun.controlador;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import uy.plan.comun.dto.EstadoServidorDto;

/** Permite comprobar que el servidor está en funcionamiento, por ejemplo desde la aplicación web o el despliegue. */
@RestController
@RequestMapping("/api/salud")
public class ControladorSalud {

	@GetMapping
	public EstadoServidorDto consultar() {
		return new EstadoServidorDto("ok", "plan-api");
	}
}
