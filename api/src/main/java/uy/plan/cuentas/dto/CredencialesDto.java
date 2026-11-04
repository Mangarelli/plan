package uy.plan.cuentas.dto;

import jakarta.validation.constraints.NotBlank;

/** Datos del formulario de inicio de sesión (CU-07). */
public record CredencialesDto(
		@NotBlank(message = "Ingresá tu correo") String correo,
		@NotBlank(message = "Ingresá tu contraseña") String contrasena) {
}
