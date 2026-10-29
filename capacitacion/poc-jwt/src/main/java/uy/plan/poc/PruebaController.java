package uy.plan.poc;

import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints protegidos: el perfil exige un token válido y el resumen, además, el rol de administrador. */
@RestController
@RequestMapping("/api")
public class PruebaController {

	public record Perfil(String correo, String rol) {}

	// Spring Security ya validó el token antes de llegar acá y lo entrega como parámetro
	@GetMapping("/perfil")
	public Perfil perfil(@AuthenticationPrincipal Jwt token) {
		return new Perfil(token.getSubject(), token.getClaimAsString("rol"));
	}

	@GetMapping("/admin/resumen")
	public Map<String, String> resumen() {
		return Map.of("mensaje", "Solo el administrador puede ver esto");
	}
}
