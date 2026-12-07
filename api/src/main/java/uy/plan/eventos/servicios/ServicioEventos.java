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
 * Publicación de eventos (CU-19) y consulta de los eventos propios (CU-20). Las reglas del evento las valida el propio evento; este servicio busca los datos
 * relacionados, prepara las imágenes y guarda el resultado.
 * <p>
 * Pendiente para casos de uso posteriores: el aviso a los seguidores del organizador (RF-42) y la opción de
 * destacar el evento al publicarlo (RF-61).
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
		Categoria categoria = categorias.findById(datos.categoriaId()).orElse(null);
		if (categoria == null) {
			throw new DatoInvalidoException("categoriaId", "Elegí una categoría de la lista");
		}
		Departamento departamento = departamentos.findById(datos.departamentoId()).orElse(null);
		if (departamento == null) {
			throw new DatoInvalidoException("departamentoId", "Elegí un departamento de la lista");
		}

		// 3. Crear el evento: el evento valida las fechas, el precio y la ubicación (Experto)
		Evento evento = new Evento(usuario.getPerfilOrganizador(), categoria, departamento, datos.titulo(),
			datos.descripcion(), datos.fechaInicio(), datos.fechaFin(), datos.precio(), datos.direccion(),
			datos.latitud(), datos.longitud(), LocalDateTime.now(reloj));

		// 4. Agregar los enlaces externos (RF-59)
		if (datos.enlaces() != null) {
			for (EnlaceDto enlace : datos.enlaces()) {
				evento.agregarEnlace(enlace.url(), enlace.descripcion());
			}
		}

		// 5. Preparar las imágenes antes de guardar nada: cantidad (RN2), formato y peso (RF-58, RNF-07)
		List<MultipartFile> imagenesDeGaleria = soloConContenido(galeria);
		Evento.validarCantidadDeImagenes(imagenesDeGaleria.size());
		byte[] portadaOptimizada = tieneContenido(portada) ? optimizar(portada, "portada") : null;
		List<byte[]> galeriaOptimizada = new ArrayList<>();
		for (MultipartFile imagen : imagenesDeGaleria) {
			galeriaOptimizada.add(optimizar(imagen, "galeria"));
		}

		// 6. Guardar los archivos; si después falla la base, se eliminan y el evento no se publica (ER2)
		if (portadaOptimizada != null) {
			evento.ponerPortada(guardar(portadaOptimizada));
		}
		for (byte[] imagen : galeriaOptimizada) {
			evento.agregarImagenDeGaleria(guardar(imagen));
		}

		// 7. Guardar el evento: queda activo de inmediato, sin aprobación previa (RF-60)
		return new EventoDto(eventos.save(evento));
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
