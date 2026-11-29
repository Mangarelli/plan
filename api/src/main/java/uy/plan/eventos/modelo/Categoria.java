package uy.plan.eventos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Categoría de un evento: Música, Teatro, Ferias... La lista la carga el script de datos iniciales. */
@Entity
@Table(name = "categoria")
public class Categoria {

	@Id
	private Long id;

	@Column(nullable = false, length = 50, unique = true)
	private String nombre;

	protected Categoria() {
	}

	public Categoria(Long id, String nombre) {
		this.id = id;
		this.nombre = nombre;
	}

	public Long getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}
}
