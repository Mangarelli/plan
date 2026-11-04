package uy.plan.comun.dto;

import java.util.Map;

/**
 * Respuesta de error: el mensaje para mostrar y, si hay datos inválidos, el mensaje de cada campo.
 * <p>
 * Los DTO se escriben como record: una clase de solo datos en la que Java genera el constructor y los métodos
 * de acceso ({@code mensaje()}, {@code campos()}).
 */
public record ErrorDto(String mensaje, Map<String, String> campos) {
}
