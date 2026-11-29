package uy.plan.eventos.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import uy.plan.eventos.modelo.Evento;

public interface RepositorioEventos extends JpaRepository<Evento, Long> {
}
