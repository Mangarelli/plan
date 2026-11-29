package uy.plan.eventos.servicios;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import uy.plan.comun.excepciones.AccesoDenegadoException;
import uy.plan.comun.excepciones.DatoInvalidoException;
import uy.plan.comun.excepciones.NoEncontradoException;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;
import uy.plan.eventos.dto.EnlaceDto;
import uy.plan.eventos.dto.EventoDto;
import uy.plan.eventos.dto.PublicacionEventoDto;
import uy.plan.eventos.modelo.Categoria;
import uy.plan.eventos.modelo.Departamento;
import uy.plan.eventos.modelo.Evento;
import uy.plan.eventos.repositorio.RepositorioCategorias;
import uy.plan.eventos.repositorio.RepositorioDepartamentos;
import uy.plan.eventos.repositorio.RepositorioEventos;

/**
 * Publicación de eventos (CU-19). Las reglas del evento las valida el propio evento; este servicio busca los datos
 * relacionados y guarda el resultado.
 * <p>
 * Pendiente para casos de uso posteriores: las imágenes (segunda parte de CU-19), el aviso a los seguidores del
 * organizador (RF-42) y la opción de destacar el evento al publicarlo (RF-61).
 */
@Service
public class ServicioEventos {

	private final RepositorioEventos eventos;
	private final RepositorioUsuarios usuarios;
	private final RepositorioCategorias categorias;
	private final RepositorioDepartamentos departamentos;
	private final Clock reloj;

	public ServicioEventos(RepositorioEventos eventos, RepositorioUsuarios usuarios, RepositorioCategorias categorias,
			RepositorioDepartamentos departamentos, Clock reloj) {
		this.eventos = eventos;
		this.usuarios = usuarios;
		this.categorias = categorias;
		this.departamentos = departamentos;
		this.reloj = reloj;
	}

	@Transactional
	public EventoDto publicar(Long usuarioId, PublicacionEventoDto datos) {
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

		// 5. Guardar: el evento queda activo de inmediato, sin aprobación previa (RF-60)
		return new EventoDto(eventos.save(evento));
	}
}
