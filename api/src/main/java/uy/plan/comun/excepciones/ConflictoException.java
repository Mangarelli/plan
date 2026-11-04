package uy.plan.comun.excepciones;

import org.springframework.http.HttpStatus;

/** Lo que se pidió choca con datos que ya existen, por ejemplo un correo ya registrado (409). */
public class ConflictoException extends AplicacionException {

	public ConflictoException(String mensaje) {
		super(mensaje);
	}

	@Override
	public HttpStatus getEstadoHttp() {
		return HttpStatus.CONFLICT;
	}
}
