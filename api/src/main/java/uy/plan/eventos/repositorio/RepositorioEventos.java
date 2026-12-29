package uy.plan.eventos.repositorio;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import uy.plan.eventos.modelo.Evento;

public interface RepositorioEventos extends JpaRepository<Evento, Long> {

	/**
	 * Eventos de un departamento que todavía no terminaron, ordenados por la cercanía de la fecha (RF-14, RF-16).
	 * Se excluyen en la base los que ya pasaron, para no traer el historial completo; la regla de qué se muestra al
	 * público la aplica después el propio evento.
	 */
	@Query("""
		select e from Evento e
		where e.departamento.id = :departamentoId
		  and (e.fechaFin >= :ahora or (e.fechaFin is null and e.fechaInicio >= :inicioDelDia))
		order by e.fechaInicio""")
	List<Evento> noTerminadosDelDepartamento(@Param("departamentoId") Long departamentoId,
			@Param("ahora") LocalDateTime ahora, @Param("inicioDelDia") LocalDateTime inicioDelDia);

	/**
	 * Eventos que ya terminaron y todavía no figuran como finalizados (RF-67). Es la condición contraria a la de la
	 * consulta anterior: sin fecha de fin, el evento termina al cerrar el día en que empieza.
	 */
	@Query("""
		select e from Evento e
		where e.estado <> uy.plan.eventos.modelo.EstadoEvento.FINALIZADO
		  and (e.fechaFin < :ahora or (e.fechaFin is null and e.fechaInicio < :inicioDelDia))""")
	List<Evento> terminadosSinFinalizar(@Param("ahora") LocalDateTime ahora,
			@Param("inicioDelDia") LocalDateTime inicioDelDia);

	// Los eventos de un organizador, del más reciente al más antiguo (CU-20)
	List<Evento> findByOrganizadorUsuarioIdOrderByFechaInicioDesc(Long usuarioId);

	// Las imágenes de todos los eventos de un usuario, para borrar los archivos al eliminar su cuenta
	@Query("select i.url from Evento e join e.imagenes i where e.organizador.usuario.id = :usuarioId")
	List<String> urlsDeImagenesDelUsuario(@Param("usuarioId") Long usuarioId);
}
