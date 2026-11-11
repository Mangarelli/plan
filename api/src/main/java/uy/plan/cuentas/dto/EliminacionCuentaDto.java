package uy.plan.cuentas.dto;

import jakarta.validation.constraints.NotBlank;

/** Confirmación para eliminar la cuenta (CU-10): la contraseña del usuario. */
public record EliminacionCuentaDto(@NotBlank(message = "Ingresá tu contraseña para confirmar") String contrasena) {
}
