package uy.plan.eventos.modelo;

import uy.plan.comun.excepciones.AplicacionException;

/**
 * Estado de un evento (patrón Estado). Cada estado decide si el evento se muestra al público, si su organizador
 * puede editarlo y a qué estado pasa al inactivarlo o reactivarlo, de modo que el resto del código no pregunta por
 * cada estado: le pide que responda.
 * <p>
 * Un evento se publica activo (RF-60). El organizador puede inactivarlo y reactivarlo (RF-64, RF-65), el
 * administrador ocultarlo (RF-82) y pasa a finalizado cuando termina (RF-67). Se guarda en la base con su nombre.
 */
public enum EstadoEvento {

	ACTIVO {
		@Override
		public boolean esVisibleAlPublico() {
			return true;
		}

		@Override
		public boolean sePuedeEditar() {
			return true;
		}

		@Override
		public EstadoEvento inactivar() {
			return INACTIVO;
		}
	},

	INACTIVO {
		@Override
		public boolean esVisibleAlPublico() {
			return false;
		}

		@Override
		public boolean sePuedeEditar() {
			return true;
		}

		@Override
		public EstadoEvento reactivar() {
			return ACTIVO;
		}
	},

	OCULTO {
		@Override
		public boolean esVisibleAlPublico() {
			return false;
		}

		@Override
		public boolean sePuedeEditar() {
			return false;
		}
	},

	FINALIZADO {
		@Override
		public boolean esVisibleAlPublico() {
			return false;
		}

		@Override
		public boolean sePuedeEditar() {
			return false;
		}
	};

	public abstract boolean esVisibleAlPublico();

	// Un evento finalizado no se edita, se renueva (CU-24); uno oculto por moderación queda como fue revisado
	public abstract boolean sePuedeEditar();

	// Estado al que pasa el evento cuando su organizador lo inactiva. Solo el estado activo lo permite
	public EstadoEvento inactivar() {
		throw new AplicacionException("Solo se pueden inactivar los eventos activos que no hayan terminado");
	}

	// Estado al que pasa cuando su organizador lo reactiva. Solo el inactivo lo permite: uno oculto por el
	// administrador no lo puede volver a mostrar el organizador
	public EstadoEvento reactivar() {
		throw new AplicacionException("Solo se pueden reactivar los eventos inactivos que no hayan terminado");
	}
}
