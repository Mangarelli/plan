package uy.plan.cuentas.dto;

/** Respuesta al registrarse o iniciar sesión: el token que la web guarda y los datos de la cuenta. */
public record SesionDto(String token, UsuarioDto usuario) {
}
