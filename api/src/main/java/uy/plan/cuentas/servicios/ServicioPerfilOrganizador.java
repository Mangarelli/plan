package uy.plan.cuentas.servicios;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import uy.plan.comun.excepciones.ConflictoException;
import uy.plan.comun.excepciones.NoEncontradoException;
import uy.plan.cuentas.dto.PerfilOrganizadorDto;
import uy.plan.cuentas.modelo.PerfilOrganizador;
import uy.plan.cuentas.modelo.Usuario;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;

/**
 * Activación y edición del perfil de organizador (CU-18). Las reglas están en el modelo: el usuario decide si
 * puede activar el perfil y el perfil valida su WhatsApp; este servicio busca al usuario y guarda los cambios.
 * <p>
 * La foto del perfil (RF-51) se agrega cuando la plataforma permita subir imágenes, junto con la portada de los
 * eventos (CU-19).
 */
@Service
public class ServicioPerfilOrganizador {

	private final RepositorioUsuarios usuarios;

	public ServicioPerfilOrganizador(RepositorioUsuarios usuarios) {
		this.usuarios = usuarios;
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
