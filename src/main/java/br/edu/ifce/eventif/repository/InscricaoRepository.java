package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Repositório Spring Data JPA para Inscricao (consultas derivadas para vagas, duplicidade, cancelamento e certificados)
public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {

    // Executa SELECT COUNT(*) para contar inscritos em uma atividade e calcular vagas restantes
    long countByAtividadeId(Long atividadeId);

    // Conta o total de inscrições em todas as atividades de um evento (usado para validar exclusão segura do evento)
    long countByAtividadeEventoId(Long eventoId);

    // Lista inscritos de uma atividade em ordem alfabética já carregando o participante (evita N+1 e LazyInitializationException)
    @EntityGraph(attributePaths = "usuario")
    List<Inscricao> findByAtividadeIdOrderByUsuarioNomeAsc(Long atividadeId);

    // Verifica de forma eficiente se o usuário já possui inscrição na atividade (evita duplicidade)
    boolean existsByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);

    // EX02: verifica se o participante já tem inscrição em outra atividade cujo intervalo [inicio, fim) sobrepõe o da nova atividade
    boolean existsByUsuarioIdAndAtividadeInicioLessThanAndAtividadeFimGreaterThan(
            Long usuarioId, LocalDateTime fim, LocalDateTime inicio
    );

    // Busca a inscrição específica de um usuário em uma atividade
    Optional<Inscricao> findByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);

    // Busca inscrição pelo id validando que pertence ao usuário informado (segurança no cancelamento/certificado)
    Optional<Inscricao> findByIdAndUsuarioId(Long id, Long usuarioId);

    // Lista todas as inscrições do participante da mais recente para a mais antiga ("Minhas inscrições")
    List<Inscricao> findByUsuarioIdOrderByDataHoraDesc(Long usuarioId);

    // Navega por atividade -> evento -> status para buscar inscrições com presença confirmada em eventos encerrados
    List<Inscricao> findByUsuarioIdAndPresenteTrueAndAtividadeEventoStatus(Long usuarioId, StatusEvento status);

    // Lista atividades de um evento específico em que o usuário teve presença confirmada (cálculo de carga horária do certificado)
    List<Inscricao> findByUsuarioIdAndAtividadeEventoIdAndPresenteTrue(Long usuarioId, Long eventoId);
}
