package uy.plan.comun;

import org.springframework.http.HttpStatus;

/**
 * Error de negocio que se informa a la aplicación web con un código HTTP y un mensaje en lenguaje simple (RNF-03).
 * Cada módulo define los suyos extendiendo esta clase.
 */
public class ErrorDeSolicitud extends RuntimeException {

	private final HttpStatus estado;

	public ErrorDeSolicitud(HttpStatus estado, String mensaje) {
		super(mensaje);
		this.estado = estado;
	}

	public HttpStatus getEstado() {
		return estado;
	}
}
