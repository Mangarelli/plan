package uy.plan.comun.almacenamiento;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Guardado y eliminación de archivos en la carpeta local. */
class AlmacenamientoLocalTest {

	@TempDir
	Path carpeta;

	@Test
	void guardaElArchivoConUnNombreUnicoYDevuelveSuDireccion() throws IOException {
		AlmacenamientoLocal almacenamiento = new AlmacenamientoLocal(carpeta.toString());

		String primera = almacenamiento.guardar(new byte[] { 1, 2, 3 }, "jpg");
		String segunda = almacenamiento.guardar(new byte[] { 4 }, "jpg");

		assertThat(primera).startsWith("/archivos/").endsWith(".jpg").isNotEqualTo(segunda);
		assertThat(Files.readAllBytes(carpeta.resolve(primera.substring("/archivos/".length())))).containsExactly(1, 2, 3);
	}

	@Test
	void eliminaElArchivo() {
		AlmacenamientoLocal almacenamiento = new AlmacenamientoLocal(carpeta.toString());
		String url = almacenamiento.guardar(new byte[] { 1 }, "jpg");

		almacenamiento.eliminar(url);

		assertThat(carpeta.resolve(url.substring("/archivos/".length()))).doesNotExist();
	}

	@Test
	void noBorraNadaFueraDeSuCarpeta() throws IOException {
		Path ajeno = Files.writeString(carpeta.resolve("ajeno.txt"), "no borrar");
		AlmacenamientoLocal almacenamiento = new AlmacenamientoLocal(carpeta.resolve("imagenes").toString());

		almacenamiento.eliminar("/archivos/../ajeno.txt");

		assertThat(ajeno).exists();
	}
}
