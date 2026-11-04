package uy.plan.cuentas.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import uy.plan.cuentas.modelo.Usuario;

/**
 * Acceso a la tabla usuario. Spring Data genera las consultas a partir del nombre de cada método
 * (findByCorreo busca por la columna correo); además hereda save, findById y delete, entre otros.
 */
public interface RepositorioUsuarios extends JpaRepository<Usuario, Long> {

	Optional<Usuario> findByCorreo(String correo);

	boolean existsByCorreo(String correo);
}
