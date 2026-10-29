package uy.plan.poc;

import java.time.Duration;
import java.time.Instant;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/**
 * Emite el token que recibe el usuario al iniciar sesión. El token contiene quién es (subject), su rol y hasta
 * cuándo vale, firmado con la clave del servidor: si alguien lo modifica, la firma deja de coincidir.
 */
@Service
public class TokenService {

	static final Duration VIGENCIA = Duration.ofDays(7);

	private final JwtEncoder codificador;

	public TokenService(JwtEncoder codificador) {
		this.codificador = codificador;
	}

	public String emitir(UserDetails usuario) {
		Instant ahora = Instant.now();
		String rol = usuario.getAuthorities().stream()
			.map(GrantedAuthority::getAuthority)
			.map(autoridad -> autoridad.substring("ROLE_".length()))
			.findFirst()
			.orElseThrow();
		JwtClaimsSet datos = JwtClaimsSet.builder()
			.issuer("plan-api")
			.subject(usuario.getUsername())
			.issuedAt(ahora)
			.expiresAt(ahora.plus(VIGENCIA))
			.claim("rol", rol)
			.build();
		JwsHeader cabezal = JwsHeader.with(MacAlgorithm.HS256).build();
		return codificador.encode(JwtEncoderParameters.from(cabezal, datos)).getTokenValue();
	}
}
