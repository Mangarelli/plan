package uy.plan.eventos.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import uy.plan.comun.excepciones.AplicacionException;
import uy.plan.comun.excepciones.DatoInvalidoException;
import uy.plan.cuentas.modelo.PerfilOrganizador;

/**
 * Evento o actividad publicada por un organizador.
 * <p>
 * Experto: el evento valida sus propias reglas al crearse y al editarse: las fechas (RF-54), el precio y que la
 * ubicación esté dentro de Uruguay. También controla sus imágenes: una portada y hasta cuatro en la galería (RN2). Se
 * publica activo, sin aprobación previa (RF-60). Las fechas están en hora de Uruguay.
 */
@Entity
@Table(name = "evento")
public class Evento {

	// RN2: una imagen de portada y hasta cuatro en la galería
	public static final int MAXIMO_IMAGENES_GALERIA = 4;

	// Rectángulo que contiene a Uruguay, para descartar ubicaciones marcadas fuera del país
	private static final BigDecimal LATITUD_NORTE = new BigDecimal("-30.0");
	private static final BigDecimal LATITUD_SUR = new BigDecimal("-35.1");
	private static final BigDecimal LONGITUD_OESTE = new BigDecimal("-58.5");
	private static final BigDecimal LONGITUD_ESTE = new BigDecimal("-53.0");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "organizador_id")
	private PerfilOrganizador organizador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "categoria_id")
	private Categoria categoria;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "departamento_id")
	private Departamento departamento;

	@Column(nullable = false, length = 150)
	private String titulo;

	@Column(columnDefinition = "TEXT")
	private String descripcion;

	@Column(name = "fecha_inicio", nullable = false)
	private LocalDateTime fechaInicio;

	@Column(name = "fecha_fin")
	private LocalDateTime fechaFin;

	// 0 significa que el evento es gratuito
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal precio;

	@Column(length = 200)
	private String direccion;

	@Column(nullable = false, precision = 9, scale = 6)
	private BigDecimal latitud;

	@Column(nullable = false, precision = 9, scale = 6)
	private BigDecimal longitud;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private EstadoEvento estado = EstadoEvento.ACTIVO;

	@Column(name = "motivo_ocultamiento", length = 500)
	private String motivoOcultamiento;

	@Column(nullable = false)
	private int visitas;

	@Column(name = "contactos_whatsapp", nullable = false)
	private int contactosWhatsapp;

	@OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<EnlaceExterno> enlaces = new ArrayList<>();

	@OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Imagen> imagenes = new ArrayList<>();

	protected Evento() {
	}

	public Evento(PerfilOrganizador organizador, Categoria categoria, Departamento departamento, String titulo,
			String descripcion, LocalDateTime fechaInicio, LocalDateTime fechaFin, BigDecimal precio, String direccion,
			BigDecimal latitud, BigDecimal longitud, LocalDateTime ahora) {
		// 1. Un evento nuevo no puede haber empezado (RF-54)
		validarInicio(fechaInicio, ahora);

		// 2. Validar y guardar el resto de los datos
		this.organizador = organizador;
		cambiarDatos(categoria, departamento, titulo, descripcion, fechaInicio, fechaFin, precio, direccion, latitud, longitud);
	}

	/**
	 * Cambia los datos del evento (CU-21, RF-63). Los enlaces y las imágenes se cambian aparte. Un evento que ya
	 * empezó se puede editar mientras siga vigente: la fecha de inicio solo se controla si se la cambia.
	 */
	public void editar(Categoria categoria, Departamento departamento, String titulo, String descripcion,
			LocalDateTime fechaInicio, LocalDateTime fechaFin, BigDecimal precio, String direccion, BigDecimal latitud,
			BigDecimal longitud, LocalDateTime ahora) {
		// 1. El estado decide si se puede editar
		validarQueSePuedeEditar(ahora);

		// 2. Si se cambia el inicio, la fecha nueva no puede haber pasado (RF-54)
		if (!fechaInicio.equals(this.fechaInicio)) {
			validarInicio(fechaInicio, ahora);
		}

		// 3. Validar y guardar el resto de los datos
		cambiarDatos(categoria, departamento, titulo, descripcion, fechaInicio, fechaFin, precio, direccion, latitud, longitud);

		// 4. Con las fechas nuevas el evento tiene que seguir vigente, para no darlo por terminado al editarlo
		if (!estaVigente(ahora)) {
			throw new DatoInvalidoException("fechaFin", "Con estas fechas el evento ya habría terminado");
		}
	}

	public void validarQueSePuedeEditar(LocalDateTime ahora) {
		if (!sePuedeEditar(ahora)) {
			throw new AplicacionException("Solo se pueden editar los eventos activos o inactivos que no hayan terminado");
		}
	}

	public boolean sePuedeEditar(LocalDateTime ahora) {
		return estadoActual(ahora).sePuedeEditar();
	}

	private static void validarInicio(LocalDateTime fechaInicio, LocalDateTime ahora) {
		if (fechaInicio.isBefore(ahora)) {
			throw new DatoInvalidoException("fechaInicio", "La fecha de inicio ya pasó");
		}
	}

	// Reglas que se cumplen siempre, tanto al publicar el evento como al editarlo
	private void cambiarDatos(Categoria categoria, Departamento departamento, String titulo, String descripcion,
			LocalDateTime fechaInicio, LocalDateTime fechaFin, BigDecimal precio, String direccion, BigDecimal latitud,
			BigDecimal longitud) {
		// 1. Fechas (RF-54): el fin no puede ser anterior al inicio
		if (fechaFin != null && fechaFin.isBefore(fechaInicio)) {
			throw new DatoInvalidoException("fechaFin", "La fecha de fin no puede ser anterior a la de inicio");
		}

		// 2. Precio: sin precio, el evento es gratuito
		BigDecimal importe = precio == null ? BigDecimal.ZERO : precio;
		if (importe.signum() < 0) {
			throw new DatoInvalidoException("precio", "El precio no puede ser negativo");
		}

		// 3. Ubicación marcada en el mapa (RF-55), dentro de Uruguay
		if (fueraDeUruguay(latitud, longitud)) {
			throw new DatoInvalidoException("ubicacion", "Marcá en el mapa un lugar dentro de Uruguay");
		}

		// 4. Guardar los datos
		this.categoria = categoria;
		this.departamento = departamento;
		this.titulo = titulo.strip();
		this.descripcion = textoOpcional(descripcion);
		this.fechaInicio = fechaInicio;
		this.fechaFin = fechaFin;
		this.precio = importe.setScale(2, RoundingMode.HALF_UP);
		this.direccion = textoOpcional(direccion);
		// La base guarda 6 decimales, unos 10 cm
		this.latitud = latitud.setScale(6, RoundingMode.HALF_UP);
		this.longitud = longitud.setScale(6, RoundingMode.HALF_UP);
	}

	public void agregarEnlace(String url, String descripcion) {
		enlaces.add(new EnlaceExterno(this, url, descripcion));
	}

	public void quitarEnlaces() {
		enlaces.clear();
	}

	// Se llama antes de guardar los archivos, para no guardar imágenes de un evento que no se va a publicar
	public static void validarCantidadDeImagenes(int imagenesDeGaleria) {
		if (imagenesDeGaleria > MAXIMO_IMAGENES_GALERIA) {
			throw new DatoInvalidoException("galeria", "Podés cargar hasta " + MAXIMO_IMAGENES_GALERIA + " imágenes en la galería");
		}
	}

	public void ponerPortada(String url) {
		if (getPortada() != null) {
			throw new DatoInvalidoException("portada", "El evento ya tiene una imagen de portada");
		}
		imagenes.add(new Imagen(this, url, true));
	}

	public void agregarImagenDeGaleria(String url) {
		validarCantidadDeImagenes(getGaleria().size() + 1);
		imagenes.add(new Imagen(this, url, false));
	}

	/**
	 * Quita las imágenes que no están entre las conservadas y devuelve las direcciones de las que quitó, para que se
	 * borren sus archivos.
	 */
	public List<String> quitarImagenesSalvo(List<String> conservadas) {
		List<Imagen> quitadas = new ArrayList<>();
		List<String> urls = new ArrayList<>();
		for (Imagen imagen : imagenes) {
			if (!conservadas.contains(imagen.getUrl())) {
				quitadas.add(imagen);
				urls.add(imagen.getUrl());
			}
		}
		imagenes.removeAll(quitadas);
		return urls;
	}

	public String getPortada() {
		for (Imagen imagen : imagenes) {
			if (imagen.esPortada()) {
				return imagen.getUrl();
			}
		}
		return null;
	}

	public List<String> getGaleria() {
		List<String> galeria = new ArrayList<>();
		for (Imagen imagen : imagenes) {
			if (!imagen.esPortada()) {
				galeria.add(imagen.getUrl());
			}
		}
		return galeria;
	}

	public boolean esDelUsuario(Long usuarioId) {
		return organizador.getUsuario().getId().equals(usuarioId);
	}

	public boolean esGratuito() {
		return precio.signum() == 0;
	}

	public boolean esVisibleAlPublico() {
		return estado.esVisibleAlPublico();
	}

	/**
	 * Un evento está vigente hasta que termina (RF-14). Si no tiene fecha de fin, se considera vigente durante todo
	 * el día en que empieza.
	 */
	public boolean estaVigente(LocalDateTime ahora) {
		if (fechaFin != null) {
			return !fechaFin.isBefore(ahora);
		}
		return !fechaInicio.toLocalDate().isBefore(ahora.toLocalDate());
	}

	/**
	 * Estado del evento para su organizador (RF-62). Cualquier evento que ya terminó se informa como finalizado,
	 * aunque todavía no haya pasado por la tarea que lo finaliza en la base (CU-35).
	 */
	public EstadoEvento estadoActual(LocalDateTime ahora) {
		if (!estaVigente(ahora)) {
			return EstadoEvento.FINALIZADO;
		}
		return estado;
	}

	// RF-67: si el evento ya terminó, queda finalizado; si sigue vigente, conserva su estado
	public void finalizarSiTermino(LocalDateTime ahora) {
		estado = estadoActual(ahora);
	}

	// RF-64: deja de mostrarse al público, sin eliminarlo. El estado actual decide si se puede
	public void inactivar(LocalDateTime ahora) {
		estado = estadoActual(ahora).inactivar();
	}

	// RF-65: vuelve a mostrarse al público
	public void reactivar(LocalDateTime ahora) {
		estado = estadoActual(ahora).reactivar();
	}

	// Lo que se muestra al público en el listado: activo y todavía vigente
	public boolean seMuestraEnElListado(LocalDateTime ahora) {
		return esVisibleAlPublico() && estaVigente(ahora);
	}

	private static boolean fueraDeUruguay(BigDecimal latitud, BigDecimal longitud) {
		return latitud.compareTo(LATITUD_SUR) < 0 || latitud.compareTo(LATITUD_NORTE) > 0
			|| longitud.compareTo(LONGITUD_OESTE) < 0 || longitud.compareTo(LONGITUD_ESTE) > 0;
	}

	private static String textoOpcional(String texto) {
		return texto == null || texto.isBlank() ? null : texto.strip();
	}

	public Long getId() {
		return id;
	}

	public PerfilOrganizador getOrganizador() {
		return organizador;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public Departamento getDepartamento() {
		return departamento;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public LocalDateTime getFechaInicio() {
		return fechaInicio;
	}

	public LocalDateTime getFechaFin() {
		return fechaFin;
	}

	public BigDecimal getPrecio() {
		return precio;
	}

	public String getDireccion() {
		return direccion;
	}

	public BigDecimal getLatitud() {
		return latitud;
	}

	public BigDecimal getLongitud() {
		return longitud;
	}

	public EstadoEvento getEstado() {
		return estado;
	}

	public List<EnlaceExterno> getEnlaces() {
		return enlaces;
	}
}
