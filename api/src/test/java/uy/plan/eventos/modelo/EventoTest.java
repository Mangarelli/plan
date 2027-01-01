package uy.plan.eventos.modelo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static uy.plan.cuentas.UsuariosDePrueba.organizador;
import static uy.plan.cuentas.UsuariosDePrueba.usuario;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import uy.plan.comun.excepciones.AplicacionException;
import uy.plan.comun.excepciones.DatoInvalidoException;
import uy.plan.cuentas.modelo.PerfilOrganizador;

/** Reglas que valida el propio evento al publicarse (Experto) y el comportamiento de cada estado (polimorfismo). */
class EventoTest {

	private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 1, 10, 0);
	private static final BigDecimal LATITUD = new BigDecimal("-34.9011");
	private static final BigDecimal LONGITUD = new BigDecimal("-56.1645");

	private final PerfilOrganizador perfil = organizador(usuario(1, "ana@ejemplo.com", "hash")).getPerfilOrganizador();
	private final Categoria musica = new Categoria(1L, "Música");
	private final Departamento montevideo = new Departamento(10L, "Montevideo");

	@Test
	void seCreaActivoYVisibleAlPublico() {
		Evento evento = evento(AHORA.plusDays(5), AHORA.plusDays(5).plusHours(2), new BigDecimal("300"));

		assertThat(evento.getEstado()).isEqualTo(EstadoEvento.ACTIVO);
		assertThat(evento.esVisibleAlPublico()).isTrue();
		assertThat(evento.esGratuito()).isFalse();
		assertThat(evento.getTitulo()).isEqualTo("Jazz al aire libre");
		assertThat(evento.getDescripcion()).isNull();
		assertThat(evento.getLatitud()).isEqualByComparingTo("-34.901100");
	}

	@Test
	void sinPrecioEsGratuito() {
		assertThat(evento(AHORA.plusDays(1), null, null).esGratuito()).isTrue();
	}

	@Test
	void laFechaDeInicioNoPuedeHaberPasado() {
		assertThatThrownBy(() -> evento(AHORA.minusMinutes(1), null, null))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("fechaInicio"));
	}

	@Test
	void laFechaDeFinNoPuedeSerAnteriorALaDeInicio() {
		assertThatThrownBy(() -> evento(AHORA.plusDays(2), AHORA.plusDays(1), null))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("fechaFin"));
	}

	@Test
	void elPrecioNoPuedeSerNegativo() {
		assertThatThrownBy(() -> evento(AHORA.plusDays(1), null, new BigDecimal("-1")))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("precio"));
	}

	@Test
	void laUbicacionTieneQueEstarDentroDeUruguay() {
		assertThatThrownBy(() -> new Evento(perfil, musica, montevideo, "Jazz", null, AHORA.plusDays(1), null, null, null,
				new BigDecimal("-12.0464"), new BigDecimal("-77.0428"), AHORA))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("ubicacion"));
	}

	@Test
	void losEnlacesTienenQueSerDireccionesWeb() {
		Evento evento = evento(AHORA.plusDays(1), null, null);

		evento.agregarEnlace(" https://entradas.ejemplo.com ", "Comprar entradas");

		assertThat(evento.getEnlaces()).hasSize(1);
		assertThat(evento.getEnlaces().get(0).getUrl()).isEqualTo("https://entradas.ejemplo.com");
		assertThatThrownBy(() -> evento.agregarEnlace("entradas.ejemplo.com", null))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("enlaces"));
	}

	@Test
	void tieneUnaPortadaYHastaCuatroImagenesEnLaGaleria() {
		Evento evento = evento(AHORA.plusDays(1), null, null);

		evento.ponerPortada("/archivos/portada.jpg");
		for (int i = 1; i <= Evento.MAXIMO_IMAGENES_GALERIA; i++) {
			evento.agregarImagenDeGaleria("/archivos/galeria" + i + ".jpg");
		}

		assertThat(evento.getPortada()).isEqualTo("/archivos/portada.jpg");
		assertThat(evento.getGaleria()).hasSize(4);
		assertThatThrownBy(() -> evento.agregarImagenDeGaleria("/archivos/quinta.jpg"))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("galeria"));
		assertThatThrownBy(() -> evento.ponerPortada("/archivos/otra.jpg"))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("portada"));
	}

	@Test
	void conFechaDeFinEstaVigenteHastaQueTermina() {
		Evento evento = evento(AHORA.plusHours(1), AHORA.plusHours(3), null);

		assertThat(evento.estaVigente(AHORA.plusHours(2))).isTrue();
		assertThat(evento.estaVigente(AHORA.plusHours(3))).isTrue();
		assertThat(evento.estaVigente(AHORA.plusHours(4))).isFalse();
	}

	@Test
	void sinFechaDeFinEstaVigenteTodoElDiaEnQueEmpieza() {
		Evento evento = evento(AHORA.plusHours(1), null, null);

		assertThat(evento.estaVigente(AHORA.plusHours(12))).isTrue();
		assertThat(evento.estaVigente(AHORA.plusDays(1))).isFalse();
	}

	@Test
	void unEventoOcultoNoSeMuestraEnElListadoAunqueEsteVigente() {
		Evento evento = evento(AHORA.plusDays(1), null, null);
		assertThat(evento.seMuestraEnElListado(AHORA)).isTrue();

		ReflectionTestUtils.setField(evento, "estado", EstadoEvento.OCULTO);

		assertThat(evento.seMuestraEnElListado(AHORA)).isFalse();
	}

	@Test
	void paraSuOrganizadorCualquierEventoQueYaTerminoFiguraComoFinalizado() {
		Evento evento = evento(AHORA.plusHours(1), AHORA.plusHours(3), null);

		for (EstadoEvento estado : EstadoEvento.values()) {
			ReflectionTestUtils.setField(evento, "estado", estado);

			assertThat(evento.estadoActual(AHORA)).isEqualTo(estado);
			assertThat(evento.estadoActual(AHORA.plusDays(1))).isEqualTo(EstadoEvento.FINALIZADO);
		}
	}

	@Test
	void alTerminarQuedaFinalizadoYDejaDeVerseAlPublico() {
		Evento evento = evento(AHORA.plusHours(1), AHORA.plusHours(3), null);

		evento.finalizarSiTermino(AHORA.plusHours(4));

		assertThat(evento.getEstado()).isEqualTo(EstadoEvento.FINALIZADO);
		assertThat(evento.esVisibleAlPublico()).isFalse();
	}

	@Test
	void mientrasSigueVigenteNoSeFinaliza() {
		Evento evento = evento(AHORA.plusHours(1), AHORA.plusHours(3), null);

		evento.finalizarSiTermino(AHORA.plusHours(2));

		assertThat(evento.getEstado()).isEqualTo(EstadoEvento.ACTIVO);
	}

	@Test
	void soloLosEventosActivosSeMuestranAlPublico() {
		assertThat(EstadoEvento.ACTIVO.esVisibleAlPublico()).isTrue();
		assertThat(EstadoEvento.INACTIVO.esVisibleAlPublico()).isFalse();
		assertThat(EstadoEvento.OCULTO.esVisibleAlPublico()).isFalse();
		assertThat(EstadoEvento.FINALIZADO.esVisibleAlPublico()).isFalse();
	}

	@Test
	void alEditarloCambianSusDatosYConservaSuEstado() {
		Evento evento = evento(AHORA.plusDays(1), null, null);
		ReflectionTestUtils.setField(evento, "estado", EstadoEvento.INACTIVO);

		editar(evento, AHORA.plusDays(3), AHORA.plusDays(4), AHORA);

		assertThat(evento.getTitulo()).isEqualTo("Blues");
		assertThat(evento.getFechaInicio()).isEqualTo(AHORA.plusDays(3));
		assertThat(evento.getFechaFin()).isEqualTo(AHORA.plusDays(4));
		assertThat(evento.getPrecio()).isEqualByComparingTo("150");
		assertThat(evento.getEstado()).isEqualTo(EstadoEvento.INACTIVO);
	}

	@Test
	void unEventoQueYaEmpezoSePuedeEditarSinCambiarSuInicio() {
		LocalDateTime inicio = AHORA.plusHours(1);
		Evento evento = evento(inicio, AHORA.plusDays(5), null);

		editar(evento, inicio, AHORA.plusDays(6), AHORA.plusDays(2));

		assertThat(evento.getFechaFin()).isEqualTo(AHORA.plusDays(6));
	}

	@Test
	void alEditarloLaFechaDeInicioNuevaNoPuedeHaberPasado() {
		Evento evento = evento(AHORA.plusDays(1), null, null);

		assertThatThrownBy(() -> editar(evento, AHORA.minusHours(1), null, AHORA))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("fechaInicio"));
	}

	@Test
	void alEditarloNoPuedeQuedarTerminado() {
		LocalDateTime inicio = AHORA.plusHours(1);
		Evento evento = evento(inicio, AHORA.plusDays(5), null);

		// Pasaron dos días y se quiere adelantar el fin a ayer
		assertThatThrownBy(() -> editar(evento, inicio, AHORA.plusDays(1), AHORA.plusDays(2)))
			.isInstanceOfSatisfying(DatoInvalidoException.class, e -> assertThat(e.getCampos()).containsKey("fechaFin"));
	}

	@Test
	void soloSeEditanLosEventosActivosOInactivosQueNoTerminaron() {
		assertThat(EstadoEvento.ACTIVO.sePuedeEditar()).isTrue();
		assertThat(EstadoEvento.INACTIVO.sePuedeEditar()).isTrue();
		assertThat(EstadoEvento.OCULTO.sePuedeEditar()).isFalse();
		assertThat(EstadoEvento.FINALIZADO.sePuedeEditar()).isFalse();

		Evento evento = evento(AHORA.plusDays(1), null, null);
		assertThat(evento.sePuedeEditar(AHORA)).isTrue();
		assertThatThrownBy(() -> editar(evento, AHORA.plusDays(8), null, AHORA.plusDays(5)))
			.isExactlyInstanceOf(AplicacionException.class);
		assertThat(evento.getTitulo()).isEqualTo("Jazz al aire libre");
	}

	@Test
	void seQuitanSoloLasImagenesQueNoSeConservan() {
		Evento evento = evento(AHORA.plusDays(1), null, null);
		evento.ponerPortada("/archivos/portada.jpg");
		evento.agregarImagenDeGaleria("/archivos/uno.jpg");
		evento.agregarImagenDeGaleria("/archivos/dos.jpg");

		List<String> quitadas = evento.quitarImagenesSalvo(List.of("/archivos/dos.jpg"));

		assertThat(quitadas).containsExactly("/archivos/portada.jpg", "/archivos/uno.jpg");
		assertThat(evento.getPortada()).isNull();
		assertThat(evento.getGaleria()).containsExactly("/archivos/dos.jpg");
	}

	@Test
	void unEventoInactivoDejaDeMostrarseYAlReactivarloVuelve() {
		Evento evento = evento(AHORA.plusDays(1), null, null);

		evento.inactivar(AHORA);
		assertThat(evento.getEstado()).isEqualTo(EstadoEvento.INACTIVO);
		assertThat(evento.seMuestraEnElListado(AHORA)).isFalse();

		evento.reactivar(AHORA);
		assertThat(evento.getEstado()).isEqualTo(EstadoEvento.ACTIVO);
		assertThat(evento.seMuestraEnElListado(AHORA)).isTrue();
	}

	@Test
	void soloSeInactivanLosActivosYSoloSeReactivanLosInactivos() {
		for (EstadoEvento estado : List.of(EstadoEvento.INACTIVO, EstadoEvento.OCULTO, EstadoEvento.FINALIZADO)) {
			assertThatThrownBy(estado::inactivar).isExactlyInstanceOf(AplicacionException.class);
		}
		for (EstadoEvento estado : List.of(EstadoEvento.ACTIVO, EstadoEvento.OCULTO, EstadoEvento.FINALIZADO)) {
			assertThatThrownBy(estado::reactivar).isExactlyInstanceOf(AplicacionException.class);
		}
	}

	@Test
	void unEventoInactivoQueYaTerminoNoSeReactiva() {
		Evento evento = evento(AHORA.plusDays(1), null, null);
		evento.inactivar(AHORA);

		// Todavía no pasó por la tarea que lo finaliza en la base, pero ya terminó
		assertThatThrownBy(() -> evento.reactivar(AHORA.plusDays(5))).isExactlyInstanceOf(AplicacionException.class);
		assertThat(evento.getEstado()).isEqualTo(EstadoEvento.INACTIVO);
	}

	private void editar(Evento evento, LocalDateTime inicio, LocalDateTime fin, LocalDateTime ahora) {
		evento.editar(musica, montevideo, "Blues", null, inicio, fin, new BigDecimal("150"), null, LATITUD, LONGITUD, ahora);
	}

	private Evento evento(LocalDateTime inicio, LocalDateTime fin, BigDecimal precio) {
		return new Evento(perfil, musica, montevideo, " Jazz al aire libre ", "", inicio, fin, precio, " Rambla ",
			LATITUD, LONGITUD, AHORA);
	}
}
