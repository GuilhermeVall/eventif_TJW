package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Repositório Spring Data JPA para Usuario (apoio para autenticação e resolução do participante logado)
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Consulta derivada: busca usuário pelo e-mail único (usado no login e nos fluxos autenticados)
    Optional<Usuario> findByEmail(String email);

    // Consulta derivada: verifica rapidamente se já existe um usuário cadastrado com o e-mail informado
    boolean existsByEmail(String email);

    // Lista todos os usuários em ordem alfabética já carregando seus perfis para a tela do ADMIN (RF04)
    @EntityGraph(attributePaths = "perfis")
    List<Usuario> findAllByOrderByNomeAsc();
}
