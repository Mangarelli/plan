package uy.plan.cuentas.modelo;

import uy.plan.comun.excepciones.AccesoDenegadoException;

/**
 * Estado de la cuenta (patrón Estado). Cada estado decide por sí mismo si la cuenta puede usar la plataforma,
 * de modo que el resto del código no pregunta "¿está suspendida?": le pide al estado que valide el acceso.
 * Un estado nuevo se agrega con su propio comportamiento, sin tocar el código que lo usa.
 * <p>
 * Se guarda en la base con su nombre (ACTIVO o SUSPENDIDO).
 */
public enum EstadoCuenta {

	ACTIVO {
		@Override
		public void validarAcceso() {
			// Una cuenta activa puede usar la plataforma
		}
	},

	SUSPENDIDO {
		@Override
		public void validarAcceso() {
			// RF-90: una cuenta suspendida no puede iniciar sesión ni seguir usando la que tenía abierta
			throw new AccesoDenegadoException("Tu cuenta está suspendida");
		}
	};

	public abstract void validarAcceso();
}
