package uy.plan.cuentas.seguridad;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import uy.plan.cuentas.servicios.ServicioTokens;

/**
 * Renueva el token de las solicitudes autenticadas, de modo que la sesión solo vence tras siete días sin
 * actividad (RNF-11). La aplicación web reemplaza el token guardado cuando la respuesta trae el encabezado.
 * <p>
 * Se registra dentro de la cadena de seguridad, después de validar el token; no es un componente de Spring
 * para que no se registre además como filtro general, antes de la autenticación.
 */
public class RenovacionDeToken extends OncePerRequestFilter {

	private final ServicioTokens tokens;

	public RenovacionDeToken(ServicioTokens tokens) {
		this.tokens = tokens;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest solicitud, HttpServletResponse respuesta, FilterChain cadena)
			throws ServletException, IOException {
		Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
		if (autenticacion instanceof JwtAuthenticationToken jwt && tokens.correspondeRenovar(jwt.getToken())) {
			respuesta.setHeader(ServicioTokens.ENCABEZADO_RENOVADO, tokens.emitir(jwt.getName()));
		}
		cadena.doFilter(solicitud, respuesta);
	}
}
