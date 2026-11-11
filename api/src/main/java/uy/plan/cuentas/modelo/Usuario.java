package uy.plan.cuentas.modelo;

import java.util.List;
import java.util.Locale;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.security.crypto.password.PasswordEncoder;

import uy.plan.comun.excepciones.ConflictoException;
import uy.plan.comun.excepciones.DatoInvalidoException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Cuenta de una persona registrada.
 * <p>
 * Principio de Experto: el usuario tiene sus datos, así que es quien responde sobre ellos: si una contraseña es
 * la suya, si puede acceder (lo delega en su {@link EstadoCuenta}), si es organizador y qué permisos tiene (lo
 * delega en su {@link Rol}). También crea su propio perfil de organizador. La contraseña se guarda solo como hash
 * de BCrypt (RNF-08).
 */
@Entity
@Table(name = "usuario")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String nombre;

	@Column(nullable = false, length = 254, unique = true)
	private String correo;

	@Column(name = "contrasena_hash", nullable = false, length = 100)
	private String contrasenaHash;

	@Column(name = "foto_url", length = 500)
	private String fotoUrl;

	@Column(name = "departamento_id")
	private Long departamentoId;

	// En la base el rol y el estado son texto; @JdbcTypeCode evita que Hibernate espere el tipo ENUM de MySQL
	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private Rol rol = Rol.USUARIO;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private EstadoCuenta estado = EstadoCuenta.ACTIVO;

	// Al guardar o eliminar el usuario se guarda o se elimina también su perfil de organizador
	@OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL)
	private PerfilOrganizador perfilOrganizador;

	protected Usuario() {
	}

	public Usuario(String nombre, String correo, String contrasenaHash) {
		this.nombre = nombre.strip();
		this.correo = normalizarCorreo(correo);
		this.contrasenaHash = contrasenaHash;
	}

	// El correo se guarda sin espacios y en minúsculas, para que Ana@Correo.com y ana@correo.com sean el mismo
	public static String normalizarCorreo(String correo) {
		return correo.strip().toLowerCase(Locale.ROOT);
	}

	public boolean tieneContrasena(String contrasena, PasswordEncoder codificador) {
		return codificador.matches(contrasena, contrasenaHash);
	}

	public void validarAcceso() {
		estado.validarAcceso();
	}

	public boolean esOrganizador() {
		return perfilOrganizador != null;
	}

	// CU-18 / RF-48
	public PerfilOrganizador activarPerfilOrganizador(String nombrePublico, String whatsapp) {
		// 1. El rol decide si la cuenta puede ser organizadora
		rol.validarPuedeSerOrganizador();

		// 2. El perfil se activa una sola vez
		if (esOrganizador()) {
			throw new ConflictoException("Ya tenés el perfil de organizador activado");
		}

		// 3. Crear el perfil, que valida el número de WhatsApp
		perfilOrganizador = new PerfilOrganizador(this, nombrePublico, whatsapp);
		return perfilOrganizador;
	}

	// CU-10 / RF-11: el rol decide si la cuenta se puede eliminar, y se confirma con la contraseña
	public void validarEliminacion(String contrasena, PasswordEncoder codificador) {
		// 1. El rol decide si la cuenta se puede eliminar
		rol.validarPuedeEliminarCuenta();

		// 2. La contraseña confirma que quien elimina la cuenta es su dueño
		if (!tieneContrasena(contrasena, codificador)) {
			throw new DatoInvalidoException("contrasena", "La contraseña no es correcta");
		}
	}

	public List<String> getPermisos() {
		return rol.permisos(this);
	}

	public Long getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getCorreo() {
		return correo;
	}

	public String getFotoUrl() {
		return fotoUrl;
	}

	public Long getDepartamentoId() {
		return departamentoId;
	}

	public Rol getRol() {
		return rol;
	}

	public EstadoCuenta getEstado() {
		return estado;
	}

	public PerfilOrganizador getPerfilOrganizador() {
		return perfilOrganizador;
	}
}
