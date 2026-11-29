package uy.plan.eventos.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import uy.plan.eventos.dto.OpcionDto;
import uy.plan.eventos.servicios.ServicioCatalogos;

/** Categorías y departamentos, públicos porque también los usan los filtros del listado. */
@RestController
public class ControladorCatalogos {

	private final ServicioCatalogos servicioCatalogos;

	public ControladorCatalogos(ServicioCatalogos servicioCatalogos) {
		this.servicioCatalogos = servicioCatalogos;
	}

	@GetMapping("/api/categorias")
	public List<OpcionDto> categorias() {
		return servicioCatalogos.categorias();
	}

	@GetMapping("/api/departamentos")
	public List<OpcionDto> departamentos() {
		return servicioCatalogos.departamentos();
	}
}
