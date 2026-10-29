package uy.plan.poc;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

/**
 * Configuración de seguridad de la prueba de concepto. Cada solicitud protegida debe traer el token en el encabezado
 * "Authorization: Bearer ...". Spring Security verifica la firma y el vencimiento y toma el rol del propio token,
 * sin guardar sesiones en el servidor.
 */
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

	@Bean
	SecurityFilterChain filtros(HttpSecurity http) throws Exception {
		http
			.csrf(csrf -> csrf.disable())
			.sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(acceso -> acceso
				.requestMatchers("/api/registro", "/api/login", "/error").permitAll()
				.requestMatchers("/api/admin/**").hasRole("ADMINISTRADOR")
				.anyRequest().authenticated())
			.oauth2ResourceServer(servidor -> servidor.jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorDeRoles())))
			.httpBasic(basic -> basic.disable())
			.formLogin(formulario -> formulario.disable());
		return http.build();
	}

	// El rol viaja en el token como "rol": "ADMINISTRADOR"; Spring Security lo espera como ROLE_ADMINISTRADOR
	private JwtAuthenticationConverter convertidorDeRoles() {
		JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
		roles.setAuthoritiesClaimName("rol");
		roles.setAuthorityPrefix("ROLE_");
		JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
		convertidor.setJwtGrantedAuthoritiesConverter(roles);
		return convertidor;
	}

	// BCrypt guarda las contraseñas cifradas y con sal (RNF-08)
	@Bean
	PasswordEncoder codificador() {
		return new BCryptPasswordEncoder();
	}

	// Clave con la que se firman los tokens (HS256, al menos 32 caracteres). Se toma de la variable de entorno
	// JWT_CLAVE; si no está definida se genera una al azar, y los tokens emitidos dejan de valer al reiniciar.
	@Bean
	SecretKey claveJwt(@Value("${JWT_CLAVE:}") String clave) {
		byte[] bytes;
		if (clave.isBlank()) {
			bytes = new byte[32];
			new SecureRandom().nextBytes(bytes);
		}
		else {
			bytes = clave.getBytes(StandardCharsets.UTF_8);
		}
		return new SecretKeySpec(bytes, "HmacSHA256");
	}

	@Bean
	JwtEncoder jwtEncoder(SecretKey clave) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(clave));
	}

	@Bean
	JwtDecoder jwtDecoder(SecretKey clave) {
		return NimbusJwtDecoder.withSecretKey(clave).macAlgorithm(MacAlgorithm.HS256).build();
	}

	// Usuarios en memoria; en el proyecto se reemplazan por la tabla usuario. Si se define POC_ADMIN_CLAVE,
	// se crea el administrador admin@plan.uy para probar a mano el acceso por rol.
	@Bean
	UserDetailsManager usuarios(PasswordEncoder codificador, @Value("${POC_ADMIN_CLAVE:}") String claveAdmin) {
		InMemoryUserDetailsManager usuarios = new InMemoryUserDetailsManager();
		if (!claveAdmin.isBlank()) {
			usuarios.createUser(User.withUsername("admin@plan.uy")
				.password(codificador.encode(claveAdmin))
				.roles("ADMINISTRADOR")
				.build());
		}
		return usuarios;
	}
}
