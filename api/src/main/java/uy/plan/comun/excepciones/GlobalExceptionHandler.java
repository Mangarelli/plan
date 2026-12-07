package uy.plan.comun.excepciones;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import uy.plan.comun.dto.ErrorDto;

/**
 * Convierte las excepciones en respuestas para la aplicación web, todas con la misma forma ({@link ErrorDto}).
 * Así los controladores no necesitan try/catch: cuando una regla falla, la excepción llega hasta acá.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	// Errores de negocio: cada excepción sabe qué código HTTP le corresponde y si se refiere a un campo
	@ExceptionHandler(AplicacionException.class)
	public ResponseEntity<ErrorDto> errorDeNegocio(AplicacionException error) {
		return ResponseEntity.status(error.getEstadoHttp()).body(new ErrorDto(error.getMessage(), error.getCampos()));
	}

	// Datos que no cumplen las validaciones de un DTO (@NotBlank, @Email...): se informa el mensaje de cada campo
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorDto> datosInvalidos(MethodArgumentNotValidException error) {
		Map<String, String> campos = new LinkedHashMap<>();
		for (FieldError campo : error.getBindingResult().getFieldErrors()) {
			campos.putIfAbsent(campo.getField(), campo.getDefaultMessage());
		}
		return ResponseEntity.badRequest().body(new ErrorDto("Revisá los datos ingresados", campos));
	}

	// Un archivo supera el tamaño máximo configurado en spring.servlet.multipart (RF-58)
	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ErrorDto> archivoDemasiadoGrande(MaxUploadSizeExceededException error) {
		return ResponseEntity.badRequest().body(new ErrorDto("Cada imagen puede pesar hasta 10 MB", Map.of()));
	}

	// El cuerpo de la solicitud no es un JSON válido, o falta un dato de la dirección o tiene otro tipo
	@ExceptionHandler({ HttpMessageNotReadableException.class, MissingServletRequestParameterException.class,
			MethodArgumentTypeMismatchException.class })
	public ResponseEntity<ErrorDto> formatoInvalido(Exception error) {
		return ResponseEntity.badRequest().body(new ErrorDto("La solicitud no tiene el formato esperado", Map.of()));
	}
}
