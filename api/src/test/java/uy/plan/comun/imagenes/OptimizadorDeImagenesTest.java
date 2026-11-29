package uy.plan.comun.imagenes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static uy.plan.comun.imagenes.ImagenesDePrueba.imagen;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import uy.plan.comun.excepciones.DatoInvalidoException;

/** Validación y optimización de las imágenes subidas (RF-58, RNF-07). */
class OptimizadorDeImagenesTest {

	private final OptimizadorDeImagenes optimizador = new OptimizadorDeImagenes();

	@Test
	void unaImagenGrandeSeAchicaYPesaMenosDe500KB() throws IOException {
		byte[] optimizada = optimizador.optimizar(imagen(4000, 3000, "png"), 1600, "portada");

		BufferedImage resultado = ImageIO.read(new ByteArrayInputStream(optimizada));
		assertThat(resultado.getWidth()).isEqualTo(1600);
		assertThat(resultado.getHeight()).isEqualTo(1200);
		assertThat(optimizada.length).isLessThanOrEqualTo(OptimizadorDeImagenes.MAXIMO_BYTES_AL_MOSTRAR);
	}

	@Test
	void unaImagenChicaNoSeAgranda() throws IOException {
		byte[] optimizada = optimizador.optimizar(imagen(300, 200, "jpg"), 1600, "portada");

		assertThat(ImageIO.read(new ByteArrayInputStream(optimizada)).getWidth()).isEqualTo(300);
	}

	@Test
	void loQueNoEsUnaImagenSeRechazaEnSuCampo() {
		byte[] texto = "esto no es una imagen".getBytes(StandardCharsets.UTF_8);

		assertThatThrownBy(() -> optimizador.optimizar(texto, 1600, "portada"))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("portada"));
	}
}
