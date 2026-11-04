package uy.plan.cuentas.servicios;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import uy.plan.cuentas.modelo.Usuario;

/**
 * Emite los tokens de sesión. El token solo identifica al usuario (subject) y dice hasta cuándo vale; los permisos
 * y el estado de la cuenta se consultan en la base en cada solicitud (ver
 * {@link uy.plan.cuentas.seguridad.UsuarioAutenticado}).
 * <p>
 * La sesión vence tras siete días sin actividad (RNF-11): cada token vale siete días y, mientras el usuario
 * sigue usando la aplicación, el servidor le entrega uno nuevo en el encabezado {@value #ENCABEZADO_RENOVADO}.
 */
@Service
public class ServicioTokens {

	public static final String EMISOR = "plan-api";
	public static final String ENCABEZADO_RENOVADO = "X-Token-Renovado";
	public static final Duration VIGENCIA = Duration.ofDays(7);
	// Se renueva como mucho una vez por hora, para no firmar un token nuevo en cada solicitud
	public static final Duration RENOVAR_CADA = Duration.ofHours(1);

	private final JwtEncoder codificador;
	private final Clock reloj;

	public ServicioTokens(JwtEncoder codificador, Clock reloj) {
		this.codificador = codificador;
		this.reloj = reloj;
	}

	public String emitir(Usuario usuario) {
		return emitir(usuario.getId().toString());
	}

	public String emitir(String usuarioId) {
		Instant ahora = reloj.instant();
		JwtClaimsSet datos = JwtClaimsSet.builder()
			.issuer(EMISOR)
			.subject(usuarioId)
			.issuedAt(ahora)
			.expiresAt(ahora.plus(VIGENCIA))
			.build();
		JwsHeader cabezal = JwsHeader.with(MacAlgorithm.HS256).build();
		return codificador.encode(JwtEncoderParameters.from(cabezal, datos)).getTokenValue();
	}

	public boolean correspondeRenovar(Jwt token) {
		Instant emitido = token.getIssuedAt();
		if (emitido == null) {
			return true;
		}
		return emitido.plus(RENOVAR_CADA).isBefore(reloj.instant());
	}
}
