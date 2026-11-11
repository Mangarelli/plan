package uy.plan.comun.excepciones;

import java.util.Map;

import org.springframework.http.HttpStatus;

/**
 * Error de negocio: una regla de la plataforma impide lo que se pidió. El mensaje se muestra tal cual al usuario,
 * por eso se escribe en lenguaje simple (RNF-03).
 * <p>
 * Diseño polimórfico: cada subclase indica qué código HTTP le corresponde, y {@link GlobalExceptionHandler} las
 * trata a todas igual, sin preguntar de qué tipo es cada una. Esta clase base corresponde a datos que no cumplen
 * una regla (400).
 * <p>
 * Extiende RuntimeException porque Spring deshace la transacción en curso solo ante excepciones no comprobadas:
 * si una regla falla a mitad de una operación, no queda nada guardado a medias.
 */
public class AplicacionException extends RuntimeException {

	public AplicacionException(String mensaje) {
		super(mensaje);
	}

	public HttpStatus getEstadoHttp() {
		return HttpStatus.BAD_REQUEST;
	}

	// Mensajes por campo del formulario; por defecto ninguno, el error es general
	public Map<String, String> getCampos() {
		return Map.of();
	}
}
