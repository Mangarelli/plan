package uy.plan.cuentas.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos del formulario de registro (CU-06). Las anotaciones validan cada campo antes de llegar al servicio. */
public record RegistroDto(
		@NotBlank(message = "Ingresá tu nombre")
		@Size(max = 100, message = "El nombre puede tener hasta 100 caracteres")
		String nombre,

		@NotBlank(message = "Ingresá tu correo")
		@Email(message = "Ingresá un correo válido")
		@Size(max = 254, message = "El correo es demasiado largo")
		String correo,

		// RF-02: al menos 8 caracteres, con al menos una letra y un número
		@NotNull(message = "Ingresá una contraseña")
		@Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).{8,}$", message = "La contraseña debe tener al menos 8 caracteres, con letras y números")
		String contrasena,

		// RF-04. Es Boolean y no boolean para que, si no llega, se informe como un campo más y no como un error de formato
		@NotNull(message = "Para registrarte tenés que aceptar los términos de uso y la política de privacidad")
		@AssertTrue(message = "Para registrarte tenés que aceptar los términos de uso y la política de privacidad")
		Boolean aceptaTerminos) {
}
