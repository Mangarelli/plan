package uy.plan.comun.almacenamiento;

import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** En el entorno local, el servidor muestra los archivos guardados en la carpeta bajo /archivos/... */
@Configuration
@ConditionalOnProperty(name = "plan.archivos.tipo", havingValue = "local", matchIfMissing = true)
public class ConfiguracionArchivos implements WebMvcConfigurer {

	private final Path carpeta;

	// Es la misma carpeta que usa AlmacenamientoLocal para guardarlos
	public ConfiguracionArchivos(@Value("${plan.archivos.carpeta:archivos}") String carpeta) {
		this.carpeta = Path.of(carpeta).toAbsolutePath().normalize();
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registro) {
		registro.addResourceHandler(AlmacenamientoLocal.PREFIJO_URL + "**")
			.addResourceLocations(carpeta.toUri().toString());
	}
}
