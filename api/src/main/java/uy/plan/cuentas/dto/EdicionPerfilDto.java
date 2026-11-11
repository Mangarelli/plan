package uy.plan.cuentas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para editar el perfil público del organizador (RF-51). */
public record EdicionPerfilDto(
		@NotBlank(message = "Ingresá el nombre con el que publicás")
		@Size(max = 100, message = "El nombre puede tener hasta 100 caracteres")
		String nombrePublico,

		@Size(max = 1000, message = "La descripción puede tener hasta 1000 caracteres")
		String descripcion,

		@NotBlank(message = "Ingresá tu número de WhatsApp")
		@Size(max = 30, message = "Ingresá un celular uruguayo, por ejemplo 099 123 456")
		String whatsapp) {
}
