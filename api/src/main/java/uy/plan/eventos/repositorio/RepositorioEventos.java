package uy.plan.eventos.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import uy.plan.eventos.modelo.Evento;

public interface RepositorioEventos extends JpaRepository<Evento, Long> {

	// Las imágenes de todos los eventos de un usuario, para borrar los archivos al eliminar su cuenta
	@Query("select i.url from Evento e join e.imagenes i where e.organizador.usuario.id = :usuarioId")
	List<String> urlsDeImagenesDelUsuario(@Param("usuarioId") Long usuarioId);
}
