package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Repositório Spring Data JPA para Evento com suporte a consultas derivadas e paginação
public interface EventoRepository extends JpaRepository<Evento, Long> {

    // Lista eventos filtrados por status com paginação/ordenação via Pageable (retorna Page com metadados de páginas)
    Page<Evento> findByStatus(StatusEvento status, Pageable pageable);

    // Lista eventos filtrados por status e categoria específica com paginação via Pageable
    Page<Evento> findByStatusAndCategoriaId(StatusEvento status, Long categoriaId, Pageable pageable);

    // Busca um evento por id garantindo que esteja no status desejado (ex.: PUBLICADO no catálogo público)
    Optional<Evento> findByIdAndStatus(Long id, StatusEvento status);

    // Lista os eventos de um organizador ordenados pela data de início e ID (carrega categoria junto evitando N+1)
    @EntityGraph(attributePaths = "categoria")
    List<Evento> findByOrganizadorIdOrderByDataInicioDescIdDesc(Long organizadorId);

    // Verifica se há eventos associados a uma categoria antes de permitir sua exclusão pelo ADMIN (RF03)
    boolean existsByCategoriaId(Long categoriaId);
}
