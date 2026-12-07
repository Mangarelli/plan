package uy.plan.comun.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.ZoneId;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import uy.plan.cuentas.repositorio.RepositorioUsuarios;
import uy.plan.cuentas.seguridad.RenovacionDeToken;
import uy.plan.cuentas.seguridad.UsuarioAutenticado;
import uy.plan.cuentas.servicios.ServicioTokens;

/**
 * Seguridad de la API. El servidor no guarda estado de sesión: cada solicitud protegida trae el token en el
 * encabezado "Authorization: Bearer ...", y el servidor verifica la firma, el vencimiento y los roles del usuario
 * (RNF-10). Sin token o con un token inválido la respuesta es 401; con un rol insuficiente, 403.
 * <p>
 * Convención de rutas: lo que está bajo /api/organizador exige el rol de organizador y lo que está bajo /api/admin,
 * el de administrador. Las rutas públicas se agregan a la lista de permitidas a medida que se implementan.
 */
@Configuration
@EnableWebSecurity
public class ConfiguracionSeguridad {

	private static final Logger log = LoggerFactory.getLogger(ConfiguracionSeguridad.class);

	@Bean
	SecurityFilterChain filtros(HttpSecurity http, RepositorioUsuarios usuarios, ServicioTokens tokens) throws Exception {
		http
			.csrf(csrf -> csrf.disable())
			.sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(acceso -> acceso
				.requestMatchers("/api/salud", "/api/docs/**", "/error").permitAll()
				.requestMatchers(HttpMethod.POST, "/api/cuentas", "/api/cuentas/sesion").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/categorias", "/api/departamentos", "/archivos/**").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/eventos", "/api/eventos/**").permitAll()
				.requestMatchers("/api/organizador/**").hasRole("ORGANIZADOR")
				.requestMatchers("/api/admin/**").hasRole("ADMINISTRADOR")
				.anyRequest().authenticated())
			.oauth2ResourceServer(servidor -> servidor.jwt(jwt -> jwt.jwtAuthenticationConverter(new UsuarioAutenticado(usuarios))))
			.addFilterAfter(new RenovacionDeToken(tokens), BearerTokenAuthenticationFilter.class)
			.httpBasic(basic -> basic.disable())
			.formLogin(formulario -> formulario.disable());
		return http.build();
	}

	// BCrypt guarda las contraseñas cifradas y con sal (RNF-08)
	@Bean
	PasswordEncoder codificador() {
		return new BCryptPasswordEncoder();
	}

	// Clave con la que se firman los tokens (HS256), tomada de la variable de entorno JWT_CLAVE. En el entorno local
	// puede faltar: se genera una al azar y los tokens emitidos dejan de valer al reiniciar el servidor.
	@Bean
	SecretKey claveJwt(@Value("${JWT_CLAVE:}") String clave) {
		byte[] bytes;
		if (clave.isBlank()) {
			log.warn("JWT_CLAVE no está definida: se usa una clave al azar y las sesiones no sobreviven a un reinicio");
			bytes = new byte[32];
			new SecureRandom().nextBytes(bytes);
		}
		else {
			bytes = clave.getBytes(StandardCharsets.UTF_8);
			if (bytes.length < 32) {
				throw new IllegalStateException("JWT_CLAVE debe tener al menos 32 caracteres");
			}
		}
		return new SecretKeySpec(bytes, "HmacSHA256");
	}

	@Bean
	JwtEncoder jwtEncoder(SecretKey clave) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(clave));
	}

	// Además de la firma y el vencimiento, se exige que el token lo haya emitido este servidor
	@Bean
	JwtDecoder jwtDecoder(SecretKey clave) {
		NimbusJwtDecoder decodificador = NimbusJwtDecoder.withSecretKey(clave).macAlgorithm(MacAlgorithm.HS256).build();
		decodificador.setJwtValidator(JwtValidators.createDefaultWithIssuer(ServicioTokens.EMISOR));
		return decodificador;
	}

	// Hora de Uruguay, en la que se guardan las fechas de los eventos, aunque el servidor esté en otra zona horaria
	@Bean
	Clock reloj() {
		return Clock.system(ZoneId.of("America/Montevideo"));
	}
}
