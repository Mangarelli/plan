package uy.plan.comun.controlador;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import uy.plan.comun.seguridad.ConfiguracionSeguridad;
import uy.plan.cuentas.repositorio.RepositorioUsuarios;
import uy.plan.cuentas.servicios.ServicioTokens;

@WebMvcTest(ControladorSalud.class)
@Import({ ConfiguracionSeguridad.class, ServicioTokens.class })
class ControladorSaludTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private RepositorioUsuarios usuarios;

	@Test
	void elEstadoDelServidorEsPublico() throws Exception {
		mvc.perform(get("/api/salud"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estado").value("ok"));
	}

	@Test
	void elRestoDeLaApiRequiereAutenticacion() throws Exception {
		mvc.perform(get("/api/cuentas/yo"))
			.andExpect(status().isUnauthorized());
	}
}
