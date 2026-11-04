package uy.plan.cuentas;

import org.springframework.test.util.ReflectionTestUtils;

import uy.plan.cuentas.modelo.EstadoCuenta;
import uy.plan.cuentas.modelo.PerfilOrganizador;
import uy.plan.cuentas.modelo.Rol;
import uy.plan.cuentas.modelo.Usuario;

/**
 * Arma usuarios para las pruebas. El id, el rol y el estado los asigna la base o los casos de uso de
 * administración, así que en las pruebas se fijan directamente en los campos.
 */
public final class UsuariosDePrueba {

	private UsuariosDePrueba() {
	}

	public static Usuario usuario(long id, String correo, String contrasenaHash) {
		Usuario usuario = new Usuario("Ana", correo, contrasenaHash);
		ReflectionTestUtils.setField(usuario, "id", id);
		return usuario;
	}

	public static Usuario conRol(Usuario usuario, Rol rol) {
		ReflectionTestUtils.setField(usuario, "rol", rol);
		return usuario;
	}

	public static Usuario conEstado(Usuario usuario, EstadoCuenta estado) {
		ReflectionTestUtils.setField(usuario, "estado", estado);
		return usuario;
	}

	public static Usuario organizador(Usuario usuario) {
		ReflectionTestUtils.setField(usuario, "perfilOrganizador", new PerfilOrganizador(usuario, "Ana Eventos", "099123456"));
		return usuario;
	}
}
