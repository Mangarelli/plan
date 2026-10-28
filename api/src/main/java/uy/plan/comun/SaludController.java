package uy.plan.comun;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Permite comprobar que el servidor está en funcionamiento, por ejemplo desde la aplicación web o el despliegue. */
@RestController
@RequestMapping("/api/salud")
public class SaludController {

	public record Estado(String estado, String servicio) {}

	@GetMapping
	public Estado consultar() {
		return new Estado("ok", "plan-api");
	}
}
