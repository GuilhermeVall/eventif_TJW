package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Repositório Spring Data JPA para Categoria (herda CRUD padrão, paginação e ordenação de JpaRepository)
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // Consulta derivada: retorna todas as categorias em ordem alfabética (ex.: filtro do catálogo)
    List<Categoria> findAllByOrderByNomeAsc();

    // Consulta derivada: busca categoria pelo nome ignorando maiúsculas/minúsculas
    Optional<Categoria> findByNomeIgnoreCase(String nome);
}
