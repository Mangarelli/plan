package uy.plan.cuentas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import uy.plan.comun.excepciones.DatoInvalidoException;

/**
 * Perfil público de un usuario que publica eventos (RF-48 a RF-51). Tenerlo es lo que convierte a un usuario en
 * organizador.
 * <p>
 * Experto: el perfil valida y normaliza su propio número de WhatsApp (RF-50). Se guarda en formato internacional
 * sin signos (59899123456), que es el que usa el enlace de WhatsApp, y se muestra en formato local (099 123 456).
 */
@Entity
@Table(name = "perfil_organizador")
public class PerfilOrganizador {

	private static final String PREFIJO_URUGUAY = "598";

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
		this.nombrePublico = nombrePublico.strip();
		this.whatsapp = normalizarWhatsapp(whatsapp);
	}

	// RF-51: el nombre, la descripción y el WhatsApp se pueden cambiar; la descripción vacía se guarda como nula
	public void editar(String nombrePublico, String descripcion, String whatsapp) {
		this.nombrePublico = nombrePublico.strip();
		this.descripcion = descripcion == null || descripcion.isBlank() ? null : descripcion.strip();
		this.whatsapp = normalizarWhatsapp(whatsapp);
	}

	/**
	 * Acepta un celular uruguayo escrito de las formas habituales (099 123 456, 099-123-456, +598 99 123 456) y lo
	 * devuelve en formato internacional sin signos.
	 */
	public static String normalizarWhatsapp(String numero) {
		// 1. Quitar espacios, guiones, puntos y paréntesis
		String digitos = numero.replaceAll("[\\s\\-().]", "");

		// 2. Quitar el prefijo internacional de Uruguay, si lo tiene
		if (digitos.startsWith("+" + PREFIJO_URUGUAY)) {
			digitos = digitos.substring(4);
		}
		else if (digitos.startsWith(PREFIJO_URUGUAY)) {
			digitos = digitos.substring(3);
		}

		// 3. Quitar el 0 inicial del celular
		if (digitos.startsWith("0")) {
			digitos = digitos.substring(1);
		}

		// 4. Sin el 0, un celular uruguayo tiene 8 dígitos y empieza con 9
		if (!digitos.matches("9\\d{7}")) {
			throw new DatoInvalidoException("whatsapp", "Ingresá un celular uruguayo, por ejemplo 099 123 456");
		}
		return PREFIJO_URUGUAY + digitos;
	}

	// RF-51: cambia la foto y devuelve la anterior, para que se pueda borrar el archivo
	public String cambiarFoto(String url) {
		String anterior = fotoUrl;
		fotoUrl = url;
		return anterior;
	}

	// 59899123456 -> 099 123 456
	public String getWhatsappLocal() {
		String local = "0" + whatsapp.substring(PREFIJO_URUGUAY.length());
		return local.substring(0, 3) + " " + local.substring(3, 6) + " " + local.substring(6);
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
