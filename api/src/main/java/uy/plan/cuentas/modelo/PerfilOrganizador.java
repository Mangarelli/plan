package uy.plan.cuentas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Perfil público de un usuario que publica eventos (RF-48 a RF-51). Tenerlo es lo que convierte a un usuario en
 * organizador; la activación y la edición del perfil llegan con CU-18.
 */
@Entity
@Table(name = "perfil_organizador")
public class PerfilOrganizador {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne
	@JoinColumn(name = "usuario_id", nullable = false, unique = true)
	private Usuario usuario;

	@Column(name = "nombre_publico", nullable = false, length = 100)
	private String nombrePublico;

	@Column(length = 1000)
	private String descripcion;

	@Column(name = "foto_url", length = 500)
	private String fotoUrl;

	@Column(nullable = false, length = 20)
	private String whatsapp;

	protected PerfilOrganizador() {
	}

	public PerfilOrganizador(Usuario usuario, String nombrePublico, String whatsapp) {
		this.usuario = usuario;
		this.nombrePublico = nombrePublico;
		this.whatsapp = whatsapp;
	}

	public Long getId() {
		return id;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public String getNombrePublico() {
		return nombrePublico;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public String getFotoUrl() {
		return fotoUrl;
	}

	public String getWhatsapp() {
		return whatsapp;
	}
}
