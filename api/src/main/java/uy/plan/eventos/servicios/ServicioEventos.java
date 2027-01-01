package uy.plan.eventos.servicios;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import uy.plan.comun.almacenamiento.AlmacenamientoDeArchivos;
import uy.plan.comun.excepciones.AccesoDenegadoException;
import uy.plan.comun.excepciones.DatoInvalidoException;
import uy.plan.comun.excepciones.NoEncontradoException;
import uy.plan.comun.imagenes.OptimizadorDeImagenes;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;
import uy.plan.eventos.dto.EnlaceDto;
import uy.plan.eventos.dto.EventoDelOrganizadorDto;
import uy.plan.eventos.dto.EventoDto;
import uy.plan.eventos.dto.PublicacionEventoDto;
import uy.plan.eventos.modelo.Categoria;
import uy.plan.eventos.modelo.Departamento;
import uy.plan.eventos.modelo.Evento;
import uy.plan.eventos.repositorio.RepositorioCategorias;
import uy.plan.eventos.repositorio.RepositorioDepartamentos;
import uy.plan.eventos.repositorio.RepositorioEventos;

/**
 * Publicación de eventos (CU-19), consulta de los eventos propios (CU-20), edición (CU-21), inactivación y
 * reactivación (CU-22) y eliminación (CU-23). Las reglas del evento las valida el propio evento; este servicio busca
 * los datos relacionados, prepara las imágenes y guarda el resultado.
 * <p>
 * Pendiente para casos de uso posteriores: el aviso a los seguidores del organizador (RF-42) y la opción de
 * destacar el evento al publicarlo (RF-61), y el aviso a quienes agendaron un evento que se modifica o se cancela (RF-43).
 */
@Service
public class ServicioEventos {

	// Lado más largo de las imágenes de los eventos, suficiente para verlas a pantalla completa en una computadora
	private static final int LADO_MAXIMO_IMAGEN = 1600;

	private final RepositorioEventos eventos;
	private final RepositorioUsuarios usuarios;
	private final RepositorioCategorias categorias;
	private final RepositorioDepartamentos departamentos;
	private final OptimizadorDeImagenes optimizador;
	private final AlmacenamientoDeArchivos almacenamiento;
	private final Clock reloj;

	public ServicioEventos(RepositorioEventos eventos, RepositorioUsuarios usuarios, RepositorioCategorias categorias,
			RepositorioDepartamentos departamentos, OptimizadorDeImagenes optimizador,
			AlmacenamientoDeArchivos almacenamiento, Clock reloj) {
		this.eventos = eventos;
		this.usuarios = usuarios;
		this.categorias = categorias;
		this.departamentos = departamentos;
		this.optimizador = optimizador;
		this.almacenamiento = almacenamiento;
		this.reloj = reloj;
	}

	@Transactional
	public EventoDto publicar(Long usuarioId, PublicacionEventoDto datos, MultipartFile portada, List<MultipartFile> galeria) {
		// 1. Buscar al organizador (precondición de CU-19: tener activo el perfil de organizador)
		Usuario usuario = usuarios.findById(usuarioId).orElse(null);
		if (usuario == null) {
			throw new NoEncontradoException("La cuenta no existe");
		}
		if (!usuario.esOrganizador()) {
			throw new AccesoDenegadoException("Para publicar eventos tenés que activar tu perfil de organizador");
		}

		// 2. Buscar la categoría y el departamento elegidos
		Categoria categoria = buscarCategoria(datos.categoriaId());
		Departamento departamento = buscarDepartamento(datos.departamentoId());

		// 3. Crear el evento: el evento valida las fechas, el precio y la ubicación (Experto)
		Evento evento = new Evento(usuario.getPerfilOrganizador(), categoria, departamento, datos.titulo(),
			datos.descripcion(), datos.fechaInicio(), datos.fechaFin(), datos.precio(), datos.direccion(),
			datos.latitud(), datos.longitud(), LocalDateTime.now(reloj));

		// 4. Agregar los enlaces externos (RF-59) y las imágenes
		agregarEnlaces(evento, datos.enlaces());
		agregarImagenes(evento, portada, galeria);

		// 5. Guardar el evento: queda activo de inmediato, sin aprobación previa (RF-60)
		return new EventoDto(eventos.save(evento));
	}

	// CU-21: los datos con los que se completa el formulario de edición
	@Transactional(readOnly = true)
	public EventoDto paraEditar(Long usuarioId, Long eventoId) {
		Evento evento = buscarPropio(usuarioId, eventoId);
		evento.validarQueSePuedeEditar(LocalDateTime.now(reloj));
		return new EventoDto(evento);
	}

	/**
	 * CU-21 Editar un evento (RF-63). De las imágenes que ya tenía quedan solo las conservadas; la portada y la
	 * galería que llegan son las nuevas.
	 */
	@Transactional
	public EventoDto editar(Long usuarioId, Long eventoId, PublicacionEventoDto datos, List<String> conservadas,
			MultipartFile portada, List<MultipartFile> galeria) {
		// 1. Buscar el evento, que tiene que ser del organizador
		Evento evento = buscarPropio(usuarioId, eventoId);

		// 2. Cambiar los datos: el evento decide si se puede editar y los valida (Experto)
		evento.editar(buscarCategoria(datos.categoriaId()), buscarDepartamento(datos.departamentoId()), datos.titulo(),
			datos.descripcion(), datos.fechaInicio(), datos.fechaFin(), datos.precio(), datos.direccion(),
			datos.latitud(), datos.longitud(), LocalDateTime.now(reloj));

		// 3. Reemplazar los enlaces externos
		evento.quitarEnlaces();
		agregarEnlaces(evento, datos.enlaces());

		// 4. Quitar las imágenes que no se conservan; sus archivos se borran cuando la base confirme el cambio
		for (String url : evento.quitarImagenesSalvo(conservadas)) {
			almacenamiento.eliminarAlConfirmar(url);
		}

		// 5. Agregar las imágenes nuevas. JPA guarda los cambios al terminar la transacción
		agregarImagenes(evento, portada, galeria);
		return new EventoDto(evento);
	}

	// CU-22: el evento deja de mostrarse al público (RF-64). JPA guarda el cambio al terminar la transacción
	@Transactional
	public EventoDelOrganizadorDto inactivar(Long usuarioId, Long eventoId) {
		LocalDateTime ahora = LocalDateTime.now(reloj);
		Evento evento = buscarPropio(usuarioId, eventoId);
		evento.inactivar(ahora);
		return new EventoDelOrganizadorDto(evento, ahora);
	}

	// CU-22: el evento vuelve a mostrarse al público (RF-65)
	@Transactional
	public EventoDelOrganizadorDto reactivar(Long usuarioId, Long eventoId) {
		LocalDateTime ahora = LocalDateTime.now(reloj);
		Evento evento = buscarPropio(usuarioId, eventoId);
		evento.reactivar(ahora);
		return new EventoDelOrganizadorDto(evento, ahora);
	}

	/**
	 * CU-23 Eliminar un evento (RF-66), en cualquier estado. La base borra en cascada los "me gusta" y las agendas; los
	 * reportes y los destacados pagos se conservan sin el evento (scripts V1 y V3).
	 */
	@Transactional
	public void eliminar(Long usuarioId, Long eventoId) {
		// 1. Buscar el evento, que tiene que ser del organizador
		Evento evento = buscarPropio(usuarioId, eventoId);

		// 2. Quitar todas sus imágenes; los archivos se borran cuando la base confirme la eliminación
		for (String url : evento.quitarImagenesSalvo(List.of())) {
			almacenamiento.eliminarAlConfirmar(url);
		}

		// 3. Eliminar el evento, con sus enlaces externos
		eventos.delete(evento);
	}

	// CU-20: todos los eventos del organizador, con su estado actual; la aplicación web los agrupa por estado (RF-62)
	@Transactional(readOnly = true)
	public List<EventoDelOrganizadorDto> misEventos(Long usuarioId) {
		LocalDateTime ahora = LocalDateTime.now(reloj);
		List<EventoDelOrganizadorDto> resultado = new ArrayList<>();
		for (Evento evento : eventos.findByOrganizadorUsuarioIdOrderByFechaInicioDesc(usuarioId)) {
			resultado.add(new EventoDelOrganizadorDto(evento, ahora));
		}
		return resultado;
	}

	// Si el evento es de otro organizador se responde igual que si no existiera
	private Evento buscarPropio(Long usuarioId, Long eventoId) {
		Evento evento = eventos.findById(eventoId).orElse(null);
		if (evento == null || !evento.esDelUsuario(usuarioId)) {
			throw new NoEncontradoException("El evento no existe");
		}
		return evento;
	}

	private Categoria buscarCategoria(Long categoriaId) {
		Categoria categoria = categorias.findById(categoriaId).orElse(null);
		if (categoria == null) {
			throw new DatoInvalidoException("categoriaId", "Elegí una categoría de la lista");
		}
		return categoria;
	}

	private Departamento buscarDepartamento(Long departamentoId) {
		Departamento departamento = departamentos.findById(departamentoId).orElse(null);
		if (departamento == null) {
			throw new DatoInvalidoException("departamentoId", "Elegí un departamento de la lista");
		}
		return departamento;
	}

	private static void agregarEnlaces(Evento evento, List<EnlaceDto> enlaces) {
		if (enlaces != null) {
			for (EnlaceDto enlace : enlaces) {
				evento.agregarEnlace(enlace.url(), enlace.descripcion());
			}
		}
	}

	private void agregarImagenes(Evento evento, MultipartFile portada, List<MultipartFile> galeria) {
		// 1. Preparar las imágenes antes de guardar nada: cantidad (RN2), formato y peso (RF-58, RNF-07)
		List<MultipartFile> imagenesDeGaleria = soloConContenido(galeria);
		Evento.validarCantidadDeImagenes(evento.getGaleria().size() + imagenesDeGaleria.size());
		byte[] portadaOptimizada = tieneContenido(portada) ? optimizar(portada, "portada") : null;
		List<byte[]> galeriaOptimizada = new ArrayList<>();
		for (MultipartFile imagen : imagenesDeGaleria) {
			galeriaOptimizada.add(optimizar(imagen, "galeria"));
		}

		// 2. Guardar los archivos; si después falla la base, se eliminan y el evento queda como estaba (ER2)
		if (portadaOptimizada != null) {
			evento.ponerPortada(guardar(portadaOptimizada));
		}
		for (byte[] imagen : galeriaOptimizada) {
			evento.agregarImagenDeGaleria(guardar(imagen));
		}
	}

	private byte[] optimizar(MultipartFile archivo, String campo) {
		try {
			return optimizador.optimizar(archivo.getBytes(), LADO_MAXIMO_IMAGEN, campo);
		}
		catch (IOException e) {
			throw new UncheckedIOException("No se pudo leer la imagen subida", e);
		}
	}

	private String guardar(byte[] imagen) {
		String url = almacenamiento.guardar(imagen, "jpg");
		almacenamiento.eliminarSiSeDeshace(url);
		return url;
	}

	private static boolean tieneContenido(MultipartFile archivo) {
		return archivo != null && !archivo.isEmpty();
	}

	private static List<MultipartFile> soloConContenido(List<MultipartFile> archivos) {
		List<MultipartFile> conContenido = new ArrayList<>();
		if (archivos != null) {
			for (MultipartFile archivo : archivos) {
				if (tieneContenido(archivo)) {
					conContenido.add(archivo);
				}
			}
		}
		return conContenido;
	}
}
