package uy.plan.comun.almacenamiento;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Guarda los archivos en una carpeta del equipo, para el entorno local. El servidor los muestra en /archivos/...
 * (ver {@link ConfiguracionArchivos}).
 */
@Component
@ConditionalOnProperty(name = "plan.archivos.tipo", havingValue = "local", matchIfMissing = true)
public class AlmacenamientoLocal implements AlmacenamientoDeArchivos {

	public static final String PREFIJO_URL = "/archivos/";

	private static final Logger log = LoggerFactory.getLogger(AlmacenamientoLocal.class);

	private final Path carpeta;

	public AlmacenamientoLocal(@Value("${plan.archivos.carpeta:archivos}") String carpeta) {
		this.carpeta = Path.of(carpeta).toAbsolutePath().normalize();
	}

	@Override
	public String guardar(byte[] contenido, String extension) {
		String nombre = UUID.randomUUID() + "." + extension;
		try {
			Files.createDirectories(carpeta);
			Files.write(carpeta.resolve(nombre), contenido);
		}
		catch (IOException e) {
			throw new UncheckedIOException("No se pudo guardar el archivo " + nombre, e);
		}
		return PREFIJO_URL + nombre;
	}

	@Override
	public void eliminar(String url) {
		if (url == null || !url.startsWith(PREFIJO_URL)) {
			return;
		}
		// Solo el nombre del archivo, para que nadie pueda borrar algo fuera de la carpeta
		Path archivo = carpeta.resolve(Path.of(url.substring(PREFIJO_URL.length())).getFileName());
		try {
			Files.deleteIfExists(archivo);
		}
		catch (IOException e) {
			// Un archivo que no se pudo borrar no impide la operación; queda registrado para revisarlo
			log.warn("No se pudo eliminar el archivo {}", archivo, e);
		}
	}
}
