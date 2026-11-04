package uy.plan.comun.seguridad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ConfiguracionSeguridadTest {

	private final ConfiguracionSeguridad config = new ConfiguracionSeguridad();

	@Test
	void sinJwtClaveSeGeneraUnaClaveAlAzar() {
		assertThat(config.claveJwt("").getEncoded()).hasSize(32);
		assertThat(config.claveJwt("").getEncoded()).isNotEqualTo(config.claveJwt("").getEncoded());
	}

	@Test
	void unaJwtClaveCortaImpideArrancar() {
		assertThatThrownBy(() -> config.claveJwt("corta")).isInstanceOf(IllegalStateException.class);
	}

	@Test
	void seUsaLaJwtClaveDefinida() {
		assertThat(config.claveJwt("una-clave-de-prueba-con-32-caracteres!").getEncoded()).hasSize(38);
	}
}
