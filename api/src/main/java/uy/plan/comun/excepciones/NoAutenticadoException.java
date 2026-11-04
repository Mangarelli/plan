package uy.plan.comun.excepciones;

import org.springframework.http.HttpStatus;

/** No se pudo comprobar quién es el usuario, por ejemplo con un correo o una contraseña incorrectos (401). */
public class NoAutenticadoException extends AplicacionException {

	public NoAutenticadoException(String mensaje) {
		super(mensaje);
	}

	@Override
	public HttpStatus getEstadoHttp() {
		return HttpStatus.UNAUTHORIZED;
	}
}
