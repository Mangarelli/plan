package uy.plan.poc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;

import uy.plan.poc.CuentaService.CorreoYaRegistradoException;
import uy.plan.poc.CuentaService.CredencialesInvalidasException;

/**
 * Prueba unitaria: CuentaService se prueba sola. Sus dependencias se reemplazan por simulaciones (mocks) de Mockito,
 * a las que se les indica qué responder y luego se verifica cómo fueron usadas. No arranca Spring ni hay base de datos.
 */
@ExtendWith(MockitoExtension.class)
class CuentaServiceTest {

	@Mock
	UserDetailsManager usuarios;

	@Mock
	PasswordEncoder codificador;

	@Mock
	TokenService tokens;

	@InjectMocks
	CuentaService cuentas;

	@Test
	void registrarGuardaLaContrasenaCifradaConRolUsuario() {
		when(usuarios.userExists("ana@ejemplo.com")).thenReturn(false);
		when(codificador.encode("clave1234")).thenReturn("cifrada");

		cuentas.registrar("ana@ejemplo.com", "clave1234");

		ArgumentCaptor<UserDetails> guardado = ArgumentCaptor.forClass(UserDetails.class);
		verify(usuarios).createUser(guardado.capture());
		assertThat(guardado.getValue().getPassword()).isEqualTo("cifrada");
		assertThat(guardado.getValue().getAuthorities())
			.extracting(GrantedAuthority::getAuthority)
			.containsExactly("ROLE_USUARIO");
	}

	@Test
	void registrarRechazaUnCorreoYaRegistrado() {
		when(usuarios.userExists("ana@ejemplo.com")).thenReturn(true);

		assertThatThrownBy(() -> cuentas.registrar("ana@ejemplo.com", "clave1234"))
			.isInstanceOf(CorreoYaRegistradoException.class);
		verify(usuarios, never()).createUser(any());
	}

	@Test
	void iniciarSesionDevuelveElTokenEmitido() {
		UserDetails ana = User.withUsername("ana@ejemplo.com").password("cifrada").roles("USUARIO").build();
		when(usuarios.loadUserByUsername("ana@ejemplo.com")).thenReturn(ana);
		when(codificador.matches("clave1234", "cifrada")).thenReturn(true);
		when(tokens.emitir(ana)).thenReturn("token");

		assertThat(cuentas.iniciarSesion("ana@ejemplo.com", "clave1234")).isEqualTo("token");
	}

	@Test
	void iniciarSesionRechazaUnaContrasenaIncorrecta() {
		UserDetails ana = User.withUsername("ana@ejemplo.com").password("cifrada").roles("USUARIO").build();
		when(usuarios.loadUserByUsername("ana@ejemplo.com")).thenReturn(ana);
		when(codificador.matches("otra1234", "cifrada")).thenReturn(false);

		assertThatThrownBy(() -> cuentas.iniciarSesion("ana@ejemplo.com", "otra1234"))
			.isInstanceOf(CredencialesInvalidasException.class);
		verify(tokens, never()).emitir(any());
	}

	@Test
	void iniciarSesionRechazaUnCorreoInexistente() {
		when(usuarios.loadUserByUsername("nadie@ejemplo.com")).thenThrow(new UsernameNotFoundException("nadie"));

		assertThatThrownBy(() -> cuentas.iniciarSesion("nadie@ejemplo.com", "clave1234"))
			.isInstanceOf(CredencialesInvalidasException.class);
	}
}
