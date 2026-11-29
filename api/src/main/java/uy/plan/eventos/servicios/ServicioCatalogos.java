package uy.plan.eventos.servicios;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import uy.plan.eventos.dto.OpcionDto;
import uy.plan.eventos.modelo.Categoria;
import uy.plan.eventos.modelo.Departamento;
import uy.plan.eventos.repositorio.RepositorioCategorias;
import uy.plan.eventos.repositorio.RepositorioDepartamentos;

/**
 * Listas de categorías y departamentos para los formularios y los filtros. Se devuelven en el orden en que las
 * carga el script de datos iniciales: los departamentos en orden alfabético y las categorías con "Otros" al final.
 */
@Service
public class ServicioCatalogos {

	private final RepositorioCategorias categorias;
	private final RepositorioDepartamentos departamentos;

	public ServicioCatalogos(RepositorioCategorias categorias, RepositorioDepartamentos departamentos) {
		this.categorias = categorias;
		this.departamentos = departamentos;
	}

	@Transactional(readOnly = true)
	public List<OpcionDto> categorias() {
		List<OpcionDto> opciones = new ArrayList<>();
		for (Categoria categoria : categorias.findAll(Sort.by("id"))) {
			opciones.add(new OpcionDto(categoria.getId(), categoria.getNombre()));
		}
		return opciones;
	}

	@Transactional(readOnly = true)
	public List<OpcionDto> departamentos() {
		List<OpcionDto> opciones = new ArrayList<>();
		for (Departamento departamento : departamentos.findAll(Sort.by("id"))) {
			opciones.add(new OpcionDto(departamento.getId(), departamento.getNombre()));
		}
		return opciones;
	}
}
