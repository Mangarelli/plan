package uy.plan.comun;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Da a todos los errores de la API la misma forma: un mensaje para mostrar y, si los datos enviados no son válidos,
 * el mensaje de cada campo, para que la aplicación web lo muestre junto al campo correspondiente.
 */
@RestControllerAdvice
public class ManejadorDeErrores {

	public record Error(String mensaje, Map<String, String> campos) {}

	@ExceptionHandler(ErrorDeSolicitud.class)
	ResponseEntity<Error> deNegocio(ErrorDeSolicitud error) {
		return ResponseEntity.status(error.getEstado()).body(new Error(error.getMessage(), Map.of()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<Error> datosInvalidos(MethodArgumentNotValidException error) {
		Map<String, String> campos = new LinkedHashMap<>();
		for (FieldError campo : error.getBindingResult().getFieldErrors()) {
			campos.putIfAbsent(campo.getField(), campo.getDefaultMessage());
		}
		return ResponseEntity.badRequest().body(new Error("Revisá los datos ingresados", campos));
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<Error> formatoInvalido(HttpMessageNotReadableException error) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new Error("La solicitud no tiene el formato esperado", Map.of()));
	}
}
