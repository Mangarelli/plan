package uy.plan.cuentas.servicios;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import uy.plan.comun.almacenamiento.AlmacenamientoDeArchivos;
import uy.plan.comun.excepciones.ConflictoException;
import uy.plan.comun.excepciones.DatoInvalidoException;
import uy.plan.comun.excepciones.NoEncontradoException;
import uy.plan.comun.imagenes.OptimizadorDeImagenes;
import uy.plan.cuentas.dto.PerfilOrganizadorDto;
import uy.plan.cuentas.modelo.PerfilOrganizador;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;

/**
 * Activación y edición del perfil de organizador (CU-18). Las reglas están en el modelo: el usuario decide si
 * puede activar el perfil y el perfil valida su WhatsApp; este servicio busca al usuario y guarda los cambios.
 * <p>
 * La foto del perfil (RF-51) se valida y se optimiza como las imágenes de los eventos.
 */
@Service
public class ServicioPerfilOrganizador {

	// La foto del perfil se muestra chica, así que alcanza con 800 píxeles de lado
	private static final int LADO_MAXIMO_FOTO = 800;

	private final RepositorioUsuarios usuarios;
	private final OptimizadorDeImagenes optimizador;
	private final AlmacenamientoDeArchivos almacenamiento;

	public ServicioPerfilOrganizador(RepositorioUsuarios usuarios, OptimizadorDeImagenes optimizador,
			AlmacenamientoDeArchivos almacenamiento) {
		this.usuarios = usuarios;
		this.optimizador = optimizador;
		this.almacenamiento = almacenamiento;
	}

	@Transactional
	public PerfilOrganizadorDto activar(Long usuarioId, String nombrePublico, String whatsapp) {
		// 1. Buscar al usuario
		Usuario usuario = buscarUsuario(usuarioId);

		// 2. Activar el perfil: el usuario valida su rol y que no lo tenga activado (Experto)
		PerfilOrganizador perfil = usuario.activarPerfilOrganizador(nombrePublico, whatsapp);

		// 3. Guardar; el perfil se guarda junto con el usuario
		try {
			usuarios.saveAndFlush(usuario);
		}
		catch (DataIntegrityViolationException e) {
			// Dos activaciones simultáneas de la misma cuenta: la base admite un solo perfil por usuario
			throw new ConflictoException("Ya tenés el perfil de organizador activado");
		}
		return new PerfilOrganizadorDto(perfil);
	}

	@Transactional(readOnly = true)
	public PerfilOrganizadorDto consultar(Long usuarioId) {
		return new PerfilOrganizadorDto(buscarPerfil(usuarioId));
	}

	@Transactional
	public PerfilOrganizadorDto editar(Long usuarioId, String nombrePublico, String descripcion, String whatsapp) {
		// 1. Buscar el perfil del usuario
		PerfilOrganizador perfil = buscarPerfil(usuarioId);

		// 2. Editarlo; el perfil valida el WhatsApp. JPA guarda los cambios al terminar la transacción
		perfil.editar(nombrePublico, descripcion, whatsapp);
		return new PerfilOrganizadorDto(perfil);
	}

	@Transactional
	public PerfilOrganizadorDto cambiarFoto(Long usuarioId, MultipartFile foto) {
		// 1. Buscar el perfil del usuario
		PerfilOrganizador perfil = buscarPerfil(usuarioId);
		if (foto == null || foto.isEmpty()) {
			throw new DatoInvalidoException("foto", "Elegí una imagen");
		}

		// 2. Validar y optimizar la imagen (RF-58, RNF-07)
		byte[] optimizada;
		try {
			optimizada = optimizador.optimizar(foto.getBytes(), LADO_MAXIMO_FOTO, "foto");
		}
		catch (IOException e) {
			throw new UncheckedIOException("No se pudo leer la imagen subida", e);
		}

		// 3. Guardar la nueva y borrar la anterior cuando la base confirme el cambio
		String nueva = almacenamiento.guardar(optimizada, "jpg");
		almacenamiento.eliminarSiSeDeshace(nueva);
		almacenamiento.eliminarAlConfirmar(perfil.cambiarFoto(nueva));
		return new PerfilOrganizadorDto(perfil);
	}

	private PerfilOrganizador buscarPerfil(Long usuarioId) {
		Usuario usuario = buscarUsuario(usuarioId);
		if (!usuario.esOrganizador()) {
			throw new NoEncontradoException("Todavía no activaste tu perfil de organizador");
		}
		return usuario.getPerfilOrganizador();
	}

	private Usuario buscarUsuario(Long usuarioId) {
		Usuario usuario = usuarios.findById(usuarioId).orElse(null);
		if (usuario == null) {
			throw new NoEncontradoException("La cuenta no existe");
		}
		return usuario;
	}
}
