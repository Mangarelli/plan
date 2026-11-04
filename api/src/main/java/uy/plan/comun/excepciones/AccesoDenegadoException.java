package uy.plan.comun.excepciones;

import org.springframework.http.HttpStatus;

/** Se sabe quién es el usuario, pero no puede hacer lo que pidió, por ejemplo con la cuenta suspendida (403). */
public class AccesoDenegadoException extends AplicacionException {

	public AccesoDenegadoException(String mensaje) {
		super(mensaje);
	}

	@Override
	public HttpStatus getEstadoHttp() {
		return HttpStatus.FORBIDDEN;
	}
}
