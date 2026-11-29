package uy.plan.eventos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Enlace externo de un evento, por ejemplo a la venta de entradas (RF-59). */
public record EnlaceDto(
		@NotBlank(message = "Ingresá la dirección del enlace")
		@Size(max = 500, message = "El enlace es demasiado largo")
		String url,

		@Size(max = 100, message = "La descripción del enlace puede tener hasta 100 caracteres")
		String descripcion) {
}
