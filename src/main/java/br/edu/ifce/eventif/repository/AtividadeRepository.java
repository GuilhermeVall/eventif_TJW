package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Atividade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Repositório Spring Data JPA para Atividade
public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    // Consulta derivada: lista todas as atividades de um evento ordenadas cronologicamente pelo horário de início
    List<Atividade> findByEventoIdOrderByInicioAsc(Long eventoId);

    // Consulta derivada: busca atividade pelo ID garantindo vínculo com o evento informado
    Optional<Atividade> findByIdAndEventoId(Long id, Long eventoId);
}
