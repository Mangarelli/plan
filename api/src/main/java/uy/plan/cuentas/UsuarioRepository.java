package uy.plan.cuentas;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	Optional<Usuario> findByCorreo(String correo);

	boolean existsByCorreo(String correo);

	// Un usuario es organizador cuando activó su perfil de organizador (CU-18)
	@Query(value = "SELECT COUNT(*) FROM perfil_organizador WHERE usuario_id = :usuarioId", nativeQuery = true)
	long contarPerfilesDeOrganizador(@Param("usuarioId") Long usuarioId);

	default boolean esOrganizador(Long usuarioId) {
		return contarPerfilesDeOrganizador(usuarioId) > 0;
	}
}
