package uy.plan.cuentas.servicios;

/**
 * Aviso de que una cuenta se va a eliminar (patrón Observador). Lo publica {@link ServicioCuentas} y lo reciben
 * los módulos que guardan algo de la cuenta fuera de la base, como las imágenes de sus eventos.
 */
public record CuentaPorEliminarse(Long usuarioId) {
}
