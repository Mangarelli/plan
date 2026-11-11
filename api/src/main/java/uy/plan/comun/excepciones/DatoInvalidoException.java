package uy.plan.comun.excepciones;

import java.util.Map;

/**
 * Un dato del formulario no cumple una regla del modelo, por ejemplo un número de WhatsApp con formato inválido
 * (400). Indica el campo, para que la aplicación web muestre el mensaje junto a él.
 */
public class DatoInvalidoException extends AplicacionException {

	private final String campo;

	public DatoInvalidoException(String campo, String mensaje) {
		super(mensaje);
		this.campo = campo;
	}

	@Override
	public Map<String, String> getCampos() {
		return Map.of(campo, getMessage());
	}
}
