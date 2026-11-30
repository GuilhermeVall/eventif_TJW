package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {

    long countByAtividadeId(Long atividadeId);

    boolean existsByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);

    Optional<Inscricao> findByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);

    Optional<Inscricao> findByIdAndUsuarioId(Long id, Long usuarioId);

    List<Inscricao> findByUsuarioIdOrderByDataHoraDesc(Long usuarioId);

    List<Inscricao> findByUsuarioIdAndPresenteTrueAndAtividadeEventoStatus(Long usuarioId, StatusEvento status);

    List<Inscricao> findByUsuarioIdAndAtividadeEventoIdAndPresenteTrue(Long usuarioId, Long eventoId);
}
