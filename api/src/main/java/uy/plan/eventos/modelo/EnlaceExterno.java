package uy.plan.eventos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import uy.plan.comun.excepciones.DatoInvalidoException;

/** Enlace a otra página relacionada con el evento, como la venta de entradas (RF-59). */
@Entity
@Table(name = "enlace_externo")
public class EnlaceExterno {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "evento_id")
	private Evento evento;

	@Column(length = 100)
	private String descripcion;

	@Column(nullable = false, length = 500)
	private String url;

	protected EnlaceExterno() {
	}

	EnlaceExterno(Evento evento, String url, String descripcion) {
		String enlace = url.strip();
		// Experto: el enlace valida que sea una dirección web, para que se pueda abrir desde la ficha
		if (!enlace.startsWith("https://") && !enlace.startsWith("http://")) {
			throw new DatoInvalidoException("enlaces", "Cada enlace tiene que empezar con https:// o http://");
		}
		this.evento = evento;
		this.url = enlace;
		this.descripcion = descripcion == null || descripcion.isBlank() ? null : descripcion.strip();
	}

	public Long getId() {
		return id;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public String getUrl() {
		return url;
	}
}
