package uy.plan.cuentas.modelo;

import java.util.ArrayList;
import java.util.List;

import uy.plan.comun.excepciones.AccesoDenegadoException;

/**
 * Rol de la cuenta (diseño polimórfico). Cada rol sabe qué permisos le da a la cuenta y si puede activar el perfil
 * de organizador, sin un if por cada tipo: un usuario común tiene el permiso de usuario y, si activó su perfil, el
 * de organizador; un administrador tiene solo el de administrador y no publica eventos (RNF-10).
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
	};

	public abstract List<String> permisos(Usuario usuario);

	public abstract void validarPuedeSerOrganizador();
}
