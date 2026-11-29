package uy.plan.eventos.servicios;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import uy.plan.comun.almacenamiento.AlmacenamientoDeArchivos;
import uy.plan.cuentas.servicios.CuentaPorEliminarse;
import uy.plan.eventos.repositorio.RepositorioEventos;

/** El observador borra los archivos de las imágenes de los eventos de la cuenta que se elimina (RNF-13). */
class LimpiezaDeImagenesDeEventosTest {

	@Test
	void alEliminarseUnaCuentaSeBorranLasImagenesDeSusEventos() {
		RepositorioEventos eventos = mock(RepositorioEventos.class);
		AlmacenamientoDeArchivos almacenamiento = mock(AlmacenamientoDeArchivos.class);
		when(eventos.urlsDeImagenesDelUsuario(7L)).thenReturn(List.of("/archivos/portada.jpg", "/archivos/galeria.jpg"));

		new LimpiezaDeImagenesDeEventos(eventos, almacenamiento).alEliminarseUnaCuenta(new CuentaPorEliminarse(7L));

		verify(almacenamiento).eliminarAlConfirmar("/archivos/portada.jpg");
		verify(almacenamiento).eliminarAlConfirmar("/archivos/galeria.jpg");
	}
}
