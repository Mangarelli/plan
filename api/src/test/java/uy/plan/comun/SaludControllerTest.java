package uy.plan.comun;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SaludController.class)
@Import(SeguridadConfig.class)
class SaludControllerTest {

	@Autowired
	private MockMvc mvc;

	@Test
	void elEstadoDelServidorEsPublico() throws Exception {
		mvc.perform(get("/api/salud"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estado").value("ok"));
	}

	@Test
	void elRestoDeLaApiRequiereAutenticacion() throws Exception {
		mvc.perform(get("/api/eventos"))
			.andExpect(status().isForbidden());
	}
}
