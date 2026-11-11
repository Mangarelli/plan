package uy.plan.cuentas.modelo;

import java.util.ArrayList;
import java.util.List;

import uy.plan.comun.excepciones.AccesoDenegadoException;

/**
 * Rol de la cuenta (diseño polimórfico). Cada rol sabe qué permisos le da a la cuenta, si puede activar el perfil
 * de organizador y si puede eliminar la cuenta, sin un if por cada tipo: un usuario común tiene el permiso de
 * usuario y, si activó su perfil, el de organizador; un administrador tiene solo el de administrador, no publica
 * eventos y no elimina su cuenta, para que la plataforma no se quede sin administración (RNF-10).
 * <p>
 * Se guarda en la base con su nombre (USUARIO o ADMINISTRADOR).
 */
public enum Rol {

	USUARIO {
		@Override
		public List<String> permisos(Usuario usuario) {
			List<String> permisos = new ArrayList<>();
			permisos.add("USUARIO");
			if (usuario.esOrganizador()) {
				permisos.add("ORGANIZADOR");
			}
			return permisos;
		}

		@Override
		public void validarPuedeSerOrganizador() {
			// Un usuario común puede activar su perfil de organizador (RF-48)
		}

		@Override
		public void validarPuedeEliminarCuenta() {
			// Un usuario común puede eliminar su cuenta (RF-11)
		}
	},

	ADMINISTRADOR {
		@Override
		public List<String> permisos(Usuario usuario) {
			List<String> permisos = new ArrayList<>();
			permisos.add("ADMINISTRADOR");
			return permisos;
		}

		@Override
		public void validarPuedeSerOrganizador() {
			throw new AccesoDenegadoException("Las cuentas de administración no pueden publicar eventos");
		}

		@Override
		public void validarPuedeEliminarCuenta() {
			throw new AccesoDenegadoException("Las cuentas de administración no se pueden eliminar desde la plataforma");
		}
	};

	public abstract List<String> permisos(Usuario usuario);

	public abstract void validarPuedeSerOrganizador();

	public abstract void validarPuedeEliminarCuenta();
}
