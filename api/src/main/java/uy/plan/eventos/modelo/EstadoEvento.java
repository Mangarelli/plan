package uy.plan.eventos.modelo;

/**
 * Estado de un evento (patrón Estado). Cada estado decide si el evento se muestra al público y si su
 * organizador puede editarlo, de modo que el resto del código no pregunta por cada estado: le pide que responda.
 * <p>
 * Un evento se publica activo (RF-60). El organizador puede inactivarlo (RF-64), el administrador ocultarlo
 * (RF-82) y pasa a finalizado cuando termina (RF-67). Se guarda en la base con su nombre.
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
}
