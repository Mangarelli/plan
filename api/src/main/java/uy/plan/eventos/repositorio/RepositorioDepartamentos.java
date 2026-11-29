package uy.plan.eventos.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import uy.plan.eventos.modelo.Departamento;

public interface RepositorioDepartamentos extends JpaRepository<Departamento, Long> {
}
