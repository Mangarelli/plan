package uy.plan.comun.excepciones;

import org.springframework.http.HttpStatus;

/** Lo que se busca no existe, por ejemplo una cuenta o un evento eliminados (404). */
public class NoEncontradoException extends AplicacionException {

	public NoEncontradoException(String mensaje) {
		super(mensaje);
	}

	@Override
	public HttpStatus getEstadoHttp() {
		return HttpStatus.NOT_FOUND;
	}
}
