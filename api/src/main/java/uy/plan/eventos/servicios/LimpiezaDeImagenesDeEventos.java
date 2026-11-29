package uy.plan.eventos.servicios;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import uy.plan.comun.almacenamiento.AlmacenamientoDeArchivos;
import uy.plan.cuentas.servicios.CuentaPorEliminarse;
import uy.plan.eventos.repositorio.RepositorioEventos;

/**
 * Observador de la eliminación de cuentas: cuando una cuenta se va a eliminar, borra los archivos de las imágenes
 * de sus eventos (RNF-13). La base elimina las filas en cascada, pero los archivos están fuera de la base.
 * <p>
 * El módulo de cuentas solo avisa; no sabe que existen los eventos ni sus imágenes.
 */
@Component
public class LimpiezaDeImagenesDeEventos {

	private final RepositorioEventos eventos;
	private final AlmacenamientoDeArchivos almacenamiento;

	public LimpiezaDeImagenesDeEventos(RepositorioEventos eventos, AlmacenamientoDeArchivos almacenamiento) {
		this.eventos = eventos;
		this.almacenamiento = almacenamiento;
	}

	@EventListener
	public void alEliminarseUnaCuenta(CuentaPorEliminarse aviso) {
		for (String url : eventos.urlsDeImagenesDelUsuario(aviso.usuarioId())) {
			almacenamiento.eliminarAlConfirmar(url);
		}
	}
}
