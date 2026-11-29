package uy.plan.comun.imagenes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

import javax.imageio.ImageIO;

/** Arma imágenes para las pruebas, con un degradé parecido al de una foto. */
public final class ImagenesDePrueba {

	private ImagenesDePrueba() {
	}

	public static byte[] imagen(int ancho, int alto, String formato) {
		BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
		Graphics2D lienzo = imagen.createGraphics();
		for (int x = 0; x < ancho; x += 8) {
			lienzo.setColor(new Color(x * 255 / ancho, 120, 255 - x * 255 / ancho));
			lienzo.fillRect(x, 0, 8, alto);
		}
		lienzo.dispose();
		ByteArrayOutputStream salida = new ByteArrayOutputStream();
		try {
			ImageIO.write(imagen, formato, salida);
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		return salida.toByteArray();
	}
}
