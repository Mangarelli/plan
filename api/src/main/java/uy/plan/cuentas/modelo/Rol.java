package uy.plan.cuentas.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Rol de la cuenta (diseño polimórfico). Cada rol sabe qué permisos le da a la cuenta, sin un if por cada tipo:
 * un usuario común tiene el permiso de usuario y, si activó su perfil, el de organizador; un administrador tiene
 * solo el de administrador (RNF-10).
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
	},

	ADMINISTRADOR {
		@Override
		public List<String> permisos(Usuario usuario) {
			List<String> permisos = new ArrayList<>();
			permisos.add("ADMINISTRADOR");
			return permisos;
		}
	};

	public abstract List<String> permisos(Usuario usuario);
}
