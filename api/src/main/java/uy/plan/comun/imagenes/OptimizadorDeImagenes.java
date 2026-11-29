package uy.plan.comun.imagenes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import org.springframework.stereotype.Component;

import uy.plan.comun.excepciones.DatoInvalidoException;

/**
 * Valida y optimiza las imágenes que suben los usuarios (RF-58, RNF-07). Acepta JPG y PNG, las achica si son muy
 * grandes y las guarda como JPG con la calidad justa para que pesen menos de 500 KB al mostrarse.
 * <p>
 * Usa la biblioteca de imágenes que trae Java (ImageIO), sin dependencias adicionales.
 */
@Component
public class OptimizadorDeImagenes {

	public static final int MAXIMO_BYTES_AL_MOSTRAR = 500 * 1024;
	private static final float[] CALIDADES = { 0.85f, 0.75f, 0.65f, 0.55f, 0.45f };

	/**
	 * @param contenido los bytes del archivo subido
	 * @param ladoMaximo el lado más largo, en píxeles, que puede tener la imagen optimizada
	 * @param campo el campo del formulario, para informar el error junto a él
	 */
	public byte[] optimizar(byte[] contenido, int ladoMaximo, String campo) {
		// 1. Leer la imagen: ImageIO reconoce JPG y PNG por su contenido, no por el nombre del archivo
		BufferedImage original = leer(contenido);
		if (original == null) {
			throw new DatoInvalidoException(campo, "La imagen tiene que ser JPG o PNG");
		}

		// 2. Achicarla si supera el tamaño máximo, sobre fondo blanco por si el PNG tiene transparencias
		BufferedImage achicada = achicar(original, ladoMaximo);

		// 3. Guardarla como JPG, bajando la calidad hasta que pese menos de 500 KB
		byte[] resultado = null;
		for (float calidad : CALIDADES) {
			resultado = comoJpg(achicada, calidad);
			if (resultado.length <= MAXIMO_BYTES_AL_MOSTRAR) {
				return resultado;
			}
		}
		return resultado;
	}

	private static BufferedImage leer(byte[] contenido) {
		try {
			return ImageIO.read(new ByteArrayInputStream(contenido));
		}
		catch (IOException e) {
			return null;
		}
	}

	private static BufferedImage achicar(BufferedImage original, int ladoMaximo) {
		double escala = Math.min(1.0, (double) ladoMaximo / Math.max(original.getWidth(), original.getHeight()));
		int ancho = Math.max(1, (int) Math.round(original.getWidth() * escala));
		int alto = Math.max(1, (int) Math.round(original.getHeight() * escala));
		BufferedImage nueva = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
		Graphics2D lienzo = nueva.createGraphics();
		lienzo.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		lienzo.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		lienzo.setColor(Color.WHITE);
		lienzo.fillRect(0, 0, ancho, alto);
		lienzo.drawImage(original, 0, 0, ancho, alto, null);
		lienzo.dispose();
		return nueva;
	}

	private static byte[] comoJpg(BufferedImage imagen, float calidad) {
		ImageWriter escritor = ImageIO.getImageWritersByFormatName("jpg").next();
		ImageWriteParam parametros = escritor.getDefaultWriteParam();
		parametros.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
		parametros.setCompressionQuality(calidad);
		ByteArrayOutputStream salida = new ByteArrayOutputStream();
		try (ImageOutputStream destino = ImageIO.createImageOutputStream(salida)) {
			escritor.setOutput(destino);
			escritor.write(null, new IIOImage(imagen, null, null), parametros);
		}
		catch (IOException e) {
			throw new UncheckedIOException("No se pudo procesar la imagen", e);
		}
		finally {
			escritor.dispose();
		}
		return salida.toByteArray();
	}
}
