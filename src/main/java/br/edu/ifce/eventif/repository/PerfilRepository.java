package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Repositório Spring Data JPA para Perfil (apoio para carga inicial de papéis e associação a usuários)
public interface PerfilRepository extends JpaRepository<Perfil, Long> {

    // Consulta derivada: busca perfil pelo nome único (ex.: ROLE_ADMIN, ROLE_ORGANIZADOR, ROLE_PARTICIPANTE)
    Optional<Perfil> findByNome(String nome);

    // Consulta derivada: verifica rapidamente se já existe um perfil cadastrado com o nome informado
    boolean existsByNome(String nome);
}
