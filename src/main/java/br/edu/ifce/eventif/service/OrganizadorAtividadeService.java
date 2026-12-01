package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.AtividadeFormDTO;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.service.dto.OrganizadorAtividadeResumo;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

// Camada de serviço para gestão de atividades e presenças em eventos próprios do organizador (RF07, RF08, RN02 e RS05)
@Service
public class OrganizadorAtividadeService {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final OrganizadorEventoService organizadorEventoService;
    private final AtividadeRepository atividadeRepository;
    private final InscricaoRepository inscricaoRepository;

    public OrganizadorAtividadeService(
            OrganizadorEventoService organizadorEventoService,
            AtividadeRepository atividadeRepository,
            InscricaoRepository inscricaoRepository
    ) {
        this.organizadorEventoService = organizadorEventoService;
        this.atividadeRepository = atividadeRepository;
        this.inscricaoRepository = inscricaoRepository;
    }

    // RF07 + RS05: lista as atividades de um evento próprio ordenadas pelo horário de início
    @Transactional(readOnly = true)
    public List<Atividade> listarAtividadesDoEvento(Long eventoId, String emailOrganizador) {
        organizadorEventoService.buscarEventoDoOrganizador(eventoId, emailOrganizador);
        return atividadeRepository.findByEventoIdOrderByInicioAsc(eventoId);
    }

    // RF07 + RS05: lista atividades de um evento próprio já acompanhadas do total de inscritos e vagas restantes
    @Transactional(readOnly = true)
    public List<OrganizadorAtividadeResumo> listarAtividadesResumoDoEvento(Long eventoId, String emailOrganizador) {
        organizadorEventoService.buscarEventoDoOrganizador(eventoId, emailOrganizador);
        return atividadeRepository.findByEventoIdOrderByInicioAsc(eventoId).stream()
                .map(atividade -> {
                    long totalInscritos = inscricaoRepository.countByAtividadeId(atividade.getId());
                    long vagasRestantes = Math.max(0L, atividade.getVagas() - totalInscritos);
                    return new OrganizadorAtividadeResumo(atividade, totalInscritos, vagasRestantes);
                })
                .toList();
    }

    // RS05: valida ownership do evento, existência da atividade, ownership da atividade e vínculo entre atividadeId e eventoId
    @Transactional(readOnly = true)
    public Atividade buscarAtividadeDoEventoDoOrganizador(Long eventoId, Long atividadeId, String emailOrganizador) {
        Evento evento = organizadorEventoService.buscarEventoDoOrganizador(eventoId, emailOrganizador);

        Atividade atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada."));

        // Proteção contra manipulação cruzada de IDs (atividade de outro organizador enviada junto com evento próprio)
        if (!atividade.getEvento().getOrganizador().getEmail().equalsIgnoreCase(evento.getOrganizador().getEmail())) {
            throw new AccessDeniedException("Você não tem permissão para acessar ou alterar atividades de outro organizador.");
        }

        if (!atividade.getEvento().getId().equals(evento.getId())) {
            throw new RecursoNaoEncontradoException("A atividade informada não pertence a este evento.");
        }

        // Inicializa dados do evento pai para uso seguro na camada de apresentação
        atividade.getEvento().getTitulo();
        return atividade;
    }

    // RF07 + RS05: monta o DTO preenchido para edição da atividade
    @Transactional(readOnly = true)
    public AtividadeFormDTO prepararFormularioEdicao(Long eventoId, Long atividadeId, String emailOrganizador) {
        Atividade atividade = buscarAtividadeDoEventoDoOrganizador(eventoId, atividadeId, emailOrganizador);
        return AtividadeFormDTO.fromEntity(atividade);
    }

    // RF07 + RN02 + RS05: cria atividade dentro de um evento próprio validando horários dentro do período do evento
    @Transactional
    public Atividade criarAtividade(Long eventoId, AtividadeFormDTO dto, String emailOrganizador) {
        Evento evento = organizadorEventoService.buscarEventoDoOrganizador(eventoId, emailOrganizador);

        if (evento.getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraDeNegocioException("Não é possível adicionar atividades a um evento já encerrado.");
        }

        validarCamposNumericos(dto.getCargaHoraria(), dto.getVagas());
        validarHorarioAtividade(dto.getInicio(), dto.getFim(), evento);

        Atividade atividade = new Atividade();
        atividade.setTitulo(dto.getTitulo().trim());
        atividade.setTipo(dto.getTipo());
        atividade.setMinistrante(dto.getMinistrante().trim());
        atividade.setInicio(dto.getInicio());
        atividade.setFim(dto.getFim());
        atividade.setCargaHoraria(dto.getCargaHoraria());
        atividade.setVagas(dto.getVagas());
        atividade.setEvento(evento);

        return atividadeRepository.save(atividade);
    }

    // RF07 + RN02 + RS05: edita atividade própria validando horários e garantindo que vagas >= total atual de inscritos
    @Transactional
    public Atividade atualizarAtividade(
            Long eventoId,
            Long atividadeId,
            AtividadeFormDTO dto,
            String emailOrganizador
    ) {
        Atividade atividade = buscarAtividadeDoEventoDoOrganizador(eventoId, atividadeId, emailOrganizador);
        Evento evento = atividade.getEvento();

        if (evento.getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraDeNegocioException("Não é possível editar atividades de um evento já encerrado.");
        }

        validarCamposNumericos(dto.getCargaHoraria(), dto.getVagas());
        validarHorarioAtividade(dto.getInicio(), dto.getFim(), evento);

        long totalInscritos = inscricaoRepository.countByAtividadeId(atividadeId);
        if (dto.getVagas() < totalInscritos) {
            throw new RegraDeNegocioException(
                    "A quantidade de vagas (" + dto.getVagas()
                            + ") não pode ser menor que o total atual de inscritos (" + totalInscritos + ")."
            );
        }

        atividade.setTitulo(dto.getTitulo().trim());
        atividade.setTipo(dto.getTipo());
        atividade.setMinistrante(dto.getMinistrante().trim());
        atividade.setInicio(dto.getInicio());
        atividade.setFim(dto.getFim());
        atividade.setCargaHoraria(dto.getCargaHoraria());
        atividade.setVagas(dto.getVagas());

        return atividadeRepository.save(atividade);
    }

    // RF07 + RS05: exclui atividade própria desde que o evento não esteja encerrado e não haja participantes inscritos
    @Transactional
    public void excluirAtividade(Long eventoId, Long atividadeId, String emailOrganizador) {
        Atividade atividade = buscarAtividadeDoEventoDoOrganizador(eventoId, atividadeId, emailOrganizador);

        if (atividade.getEvento().getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraDeNegocioException("Não é possível excluir atividades de um evento já encerrado.");
        }

        if (inscricaoRepository.countByAtividadeId(atividadeId) > 0) {
            throw new RegraDeNegocioException("Não é possível excluir uma atividade que já possui participantes inscritos.");
        }

        atividadeRepository.delete(atividade);
    }

    // RF08 + RS05: lista inscritos de uma atividade própria com dados do participante já carregados
    @Transactional(readOnly = true)
    public List<Inscricao> listarInscritosDaAtividade(Long eventoId, Long atividadeId, String emailOrganizador) {
        buscarAtividadeDoEventoDoOrganizador(eventoId, atividadeId, emailOrganizador);
        return inscricaoRepository.findByAtividadeIdOrderByUsuarioNomeAsc(atividadeId);
    }

    // RF08 + RS05: marca presente = true para os IDs enviados e presente = false para os demais inscritos da atividade
    @Transactional
    public void registrarPresencas(
            Long eventoId,
            Long atividadeId,
            List<Long> inscricoesPresentesIds,
            String emailOrganizador
    ) {
        buscarAtividadeDoEventoDoOrganizador(eventoId, atividadeId, emailOrganizador);

        Set<Long> idsPresentes = (inscricoesPresentesIds == null || inscricoesPresentesIds.isEmpty())
                ? Collections.emptySet()
                : inscricoesPresentesIds.stream()
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());

        List<Inscricao> inscricoesDaAtividade = inscricaoRepository.findByAtividadeIdOrderByUsuarioNomeAsc(atividadeId);
        for (Inscricao inscricao : inscricoesDaAtividade) {
            inscricao.setPresente(idsPresentes.contains(inscricao.getId()));
        }

        inscricaoRepository.saveAll(inscricoesDaAtividade);
    }

    // RN02: fim deve ser estritamente posterior a inicio (fim > inicio) e ambos dentro do intervalo de datas do evento
    private void validarHorarioAtividade(LocalDateTime inicio, LocalDateTime fim, Evento evento) {
        if (inicio == null || fim == null) {
            throw new RegraDeNegocioException("Os horários de início e término da atividade são obrigatórios.");
        }
        if (!fim.isAfter(inicio)) {
            throw new RegraDeNegocioException("O horário de término da atividade deve ser posterior ao horário de início.");
        }

        LocalDate dataInicioAtividade = inicio.toLocalDate();
        LocalDate dataFimAtividade = fim.toLocalDate();
        if (dataInicioAtividade.isBefore(evento.getDataInicio()) || dataFimAtividade.isAfter(evento.getDataFim())) {
            throw new RegraDeNegocioException(
                    "Os horários da atividade devem estar dentro do período do evento ("
                            + evento.getDataInicio().format(FORMATO_DATA)
                            + " a "
                            + evento.getDataFim().format(FORMATO_DATA)
                            + ")."
            );
        }
    }

    private void validarCamposNumericos(Integer cargaHoraria, Integer vagas) {
        if (cargaHoraria == null || cargaHoraria <= 0) {
            throw new RegraDeNegocioException("A carga horária da atividade deve ser maior que zero.");
        }
        if (vagas == null || vagas <= 0) {
            throw new RegraDeNegocioException("A quantidade de vagas deve ser maior que zero.");
        }
    }
}
