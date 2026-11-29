package uy.plan.eventos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Imagen de un evento: la portada (RF-56) o una de las imágenes de la galería (RF-57). */
@Entity
@Table(name = "imagen")
public class Imagen {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "evento_id")
	private Evento evento;

	@Column(nullable = false, length = 500)
	private String url;

	@Column(name = "es_portada", nullable = false)
	private boolean esPortada;

	protected Imagen() {
	}

	Imagen(Evento evento, String url, boolean esPortada) {
		this.evento = evento;
		this.url = url;
		this.esPortada = esPortada;
	}

	public Long getId() {
		return id;
	}

	public String getUrl() {
		return url;
	}

	public boolean esPortada() {
		return esPortada;
	}
}
