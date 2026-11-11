package uy.plan.cuentas.modelo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static uy.plan.cuentas.UsuariosDePrueba.usuario;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import uy.plan.comun.excepciones.DatoInvalidoException;

/** El perfil valida y normaliza su número de WhatsApp (RF-50) y permite editar sus datos (RF-51). */
class PerfilOrganizadorTest {

	@ParameterizedTest
	@ValueSource(strings = { "099123456", "099 123 456", "099-123-456", "+598 99 123 456", "59899123456", "(099) 123.456" })
	void aceptaUnCelularUruguayoEscritoDeLasFormasHabituales(String numero) {
		assertThat(PerfilOrganizador.normalizarWhatsapp(numero)).isEqualTo("59899123456");
	}

	@ParameterizedTest
	@ValueSource(strings = { "29001234", "09912345", "0991234567", "099 12a 456", "+54 9 11 1234 5678", "" })
	void rechazaLoQueNoEsUnCelularUruguayo(String numero) {
		assertThatThrownBy(() -> PerfilOrganizador.normalizarWhatsapp(numero))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("whatsapp"));
	}

	@Test
	void muestraElWhatsappEnFormatoLocal() {
		PerfilOrganizador perfil = new PerfilOrganizador(usuario(1, "ana@ejemplo.com", "hash"), "Ana Eventos", "+598 91 234 567");

		assertThat(perfil.getWhatsapp()).isEqualTo("59891234567");
		assertThat(perfil.getWhatsappLocal()).isEqualTo("091 234 567");
	}

	@Test
	void alEditarloSeActualizanLosDatosYUnaDescripcionVaciaQuedaNula() {
		PerfilOrganizador perfil = new PerfilOrganizador(usuario(1, "ana@ejemplo.com", "hash"), "Ana Eventos", "099123456");

		perfil.editar(" Ana Producciones ", "   ", "098 765 432");

		assertThat(perfil.getNombrePublico()).isEqualTo("Ana Producciones");
		assertThat(perfil.getDescripcion()).isNull();
		assertThat(perfil.getWhatsapp()).isEqualTo("59898765432");
	}
}
