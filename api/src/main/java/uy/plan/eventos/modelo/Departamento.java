package uy.plan.eventos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Uno de los 19 departamentos de Uruguay. La lista la carga el script de datos iniciales. */
@Entity
@Table(name = "departamento")
public class Departamento {

	@Id
	private Long id;

	@Column(nullable = false, length = 50, unique = true)
	private String nombre;

	protected Departamento() {
	}

	public Departamento(Long id, String nombre) {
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
