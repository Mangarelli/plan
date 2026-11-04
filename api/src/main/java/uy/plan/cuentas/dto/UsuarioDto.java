package uy.plan.cuentas.dto;

import java.util.List;

import uy.plan.cuentas.modelo.Usuario;

/**
 * Datos de la cuenta que se envían a la aplicación web. No incluye la contraseña: por eso se responde con un DTO
 * y nunca con la entidad.
 */
public record UsuarioDto(Long id, String nombre, String correo, List<String> roles) {

	public UsuarioDto(Usuario usuario) {
		this(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getPermisos());
	}
}
