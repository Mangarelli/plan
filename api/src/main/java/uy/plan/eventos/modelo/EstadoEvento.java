package uy.plan.eventos.modelo;

/**
 * Estado de un evento (patrón Estado). Cada estado decide si el evento se muestra al público, de modo que el
 * listado no pregunta por cada estado: le pide al estado que responda.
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
	},

	INACTIVO {
		@Override
		public boolean esVisibleAlPublico() {
			return false;
		}
	},

	OCULTO {
		@Override
		public boolean esVisibleAlPublico() {
			return false;
		}
	},

	FINALIZADO {
		@Override
		public boolean esVisibleAlPublico() {
			return false;
		}
	};

	public abstract boolean esVisibleAlPublico();
}
