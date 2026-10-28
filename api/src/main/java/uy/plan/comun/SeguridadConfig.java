package uy.plan.comun;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Seguridad de la API. El servidor no guarda estado de sesión: en el sprint 1 se agrega la autenticación con JWT
 * y el control de acceso por rol (RNF-10). Por ahora solo son públicos el estado del servidor y la documentación.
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
				.requestMatchers("/api/salud", "/api/docs/**").permitAll()
				.anyRequest().authenticated())
			.httpBasic(basic -> basic.disable())
			.formLogin(formulario -> formulario.disable());
		return http.build();
	}
}
