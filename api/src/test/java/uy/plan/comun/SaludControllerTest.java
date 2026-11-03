package uy.plan.comun;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import uy.plan.cuentas.TokenService;
import uy.plan.cuentas.UsuarioRepository;

@WebMvcTest(SaludController.class)
@Import({ SeguridadConfig.class, TokenService.class })
class SaludControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private UsuarioRepository usuarios;

	@Test
	void elEstadoDelServidorEsPublico() throws Exception {
		mvc.perform(get("/api/salud"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estado").value("ok"));
	}

	@Test
	void elRestoDeLaApiRequiereAutenticacion() throws Exception {
		mvc.perform(get("/api/eventos"))
			.andExpect(status().isUnauthorized());
	}
}
