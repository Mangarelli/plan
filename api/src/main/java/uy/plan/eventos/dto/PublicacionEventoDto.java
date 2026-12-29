package uy.plan.eventos.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario de publicación (CU-19) y de edición (CU-21). Las anotaciones exigen los datos obligatorios (RF-53); las reglas
 * entre datos, como el orden de las fechas, las valida el propio evento.
 */
public record PublicacionEventoDto(
		@NotBlank(message = "Ingresá el título del evento")
		@Size(max = 150, message = "El título puede tener hasta 150 caracteres")
		String titulo,

		@Size(max = 5000, message = "La descripción puede tener hasta 5000 caracteres")
		String descripcion,

		@NotNull(message = "Elegí una categoría")
		Long categoriaId,

		@NotNull(message = "Elegí el departamento")
		Long departamentoId,

		@NotNull(message = "Ingresá la fecha y la hora de inicio")
		LocalDateTime fechaInicio,

		LocalDateTime fechaFin,

		// Vacío o 0 si el evento es gratuito
		@Digits(integer = 8, fraction = 2, message = "Ingresá el precio en pesos, con hasta dos decimales")
		BigDecimal precio,

		@Size(max = 200, message = "La dirección puede tener hasta 200 caracteres")
		String direccion,

		@NotNull(message = "Marcá la ubicación en el mapa")
		BigDecimal latitud,

		@NotNull(message = "Marcá la ubicación en el mapa")
		BigDecimal longitud,

		@Size(max = 10, message = "Podés agregar hasta 10 enlaces")
		List<@Valid EnlaceDto> enlaces) {
}
