package uy.plan.cuentas.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos para activar el perfil de organizador (CU-18). El formato del WhatsApp lo valida el modelo (RF-50). */
public record ActivacionPerfilDto(
		@NotBlank(message = "Ingresá el nombre con el que vas a publicar")
		@Size(max = 100, message = "El nombre puede tener hasta 100 caracteres")
		String nombrePublico,

		@NotBlank(message = "Ingresá tu número de WhatsApp")
		@Size(max = 30, message = "Ingresá un celular uruguayo, por ejemplo 099 123 456")
		String whatsapp,

		// RF-49
		@NotNull(message = "Para publicar eventos tenés que aceptar las normas de publicación")
		@AssertTrue(message = "Para publicar eventos tenés que aceptar las normas de publicación")
		Boolean aceptaNormas) {
}
