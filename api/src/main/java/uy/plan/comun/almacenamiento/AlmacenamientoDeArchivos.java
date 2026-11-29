package uy.plan.comun.almacenamiento;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Dónde se guardan los archivos que suben los usuarios, como las imágenes de los eventos (patrón Strategy).
 * <p>
 * En el entorno local se guardan en una carpeta ({@link AlmacenamientoLocal}); en AWS se guardarán en S3, con otra
 * implementación de esta misma interfaz. El resto del código no cambia: solo pide guardar o eliminar.
 */
public interface AlmacenamientoDeArchivos {

	/** Guarda el archivo con un nombre único y devuelve la dirección con la que se muestra. */
	String guardar(byte[] contenido, String extension);

	void eliminar(String url);

	/**
	 * Si la operación de la base se deshace, elimina el archivo recién guardado, para no dejar archivos sueltos de
	 * algo que no se guardó (por ejemplo, las imágenes de un evento que no se pudo publicar).
	 */
	default void eliminarSiSeDeshace(String url) {
		if (!TransactionSynchronizationManager.isSynchronizationActive()) {
			return;
		}
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCompletion(int estado) {
				if (estado == STATUS_ROLLED_BACK) {
					eliminar(url);
				}
			}
		});
	}

	/**
	 * Elimina el archivo recién cuando la base confirma el cambio. Si la operación se deshace, la base todavía
	 * apunta al archivo, y por eso no se borra.
	 */
	default void eliminarAlConfirmar(String url) {
		if (url == null) {
			return;
		}
		if (!TransactionSynchronizationManager.isSynchronizationActive()) {
			eliminar(url);
			return;
		}
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				eliminar(url);
			}
		});
	}
}
