package uy.plan.eventos.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import uy.plan.eventos.modelo.Categoria;

public interface RepositorioCategorias extends JpaRepository<Categoria, Long> {
}
