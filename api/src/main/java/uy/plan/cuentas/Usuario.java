package uy.plan.cuentas;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Cuenta de una persona registrada. La contraseña se guarda solo como hash de BCrypt (RNF-08).
 * <p>
 * Los enumerados se guardan como texto (VARCHAR con restricción CHECK en el script); sin {@code @JdbcTypeCode},
 * Hibernate esperaría en MySQL el tipo nativo ENUM y la validación del esquema fallaría.
 */
@Entity
@Table(name = "usuario")
public class Usuario {

	public enum Rol { USUARIO, ADMINISTRADOR }

	public enum Estado { ACTIVO, SUSPENDIDO }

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

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private Rol rol = Rol.USUARIO;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private Estado estado = Estado.ACTIVO;

	protected Usuario() {
	}

	public Usuario(String nombre, String correo, String contrasenaHash) {
		this.nombre = nombre;
		this.correo = correo;
		this.contrasenaHash = contrasenaHash;
	}

	public boolean estaSuspendido() {
		return estado == Estado.SUSPENDIDO;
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

	public String getContrasenaHash() {
		return contrasenaHash;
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

	public Estado getEstado() {
		return estado;
	}
}
