package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import br.edu.ifce.eventif.service.dto.MinhaInscricaoResumo;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Camada de serviço responsável pelas regras de negócio de inscrição e cancelamento (RN03, RN04, RN05, RN06 e RS06)
@Service
public class InscricaoService {

    private static final String ROLE_PARTICIPANTE = "ROLE_PARTICIPANTE";

    private final InscricaoRepository inscricaoRepository;
    private final AtividadeRepository atividadeRepository;
    private final UsuarioRepository usuarioRepository;

    // Injeção de dependências via construtor (recomendada pelo Spring por facilitar imutabilidade e testes unitários)
    public InscricaoService(
            InscricaoRepository inscricaoRepository,
            AtividadeRepository atividadeRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.inscricaoRepository = inscricaoRepository;
        this.atividadeRepository = atividadeRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Realiza a inscrição do participante autenticado na atividade aplicando RN03, RN04, RN05 e RS06
    @Transactional
    public Inscricao inscrever(Long atividadeId, String emailParticipante) {
        // RS06: identifica o participante sempre pelo e-mail da sessão autenticada (nunca por parâmetro do formulário)
        Usuario participante = buscarUsuarioAutenticado(emailParticipante);

        Atividade atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada."));

        // RN03: só aceita inscrição em atividade cujo evento esteja PUBLICADO
        if (atividade.getEvento().getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraDeNegocioException(
                    "Inscrição não permitida: o evento precisa estar publicado para receber inscrições."
            );
        }

        // RN04: impede que o mesmo participante se inscreva duas vezes na mesma atividade
        if (inscricaoRepository.existsByUsuarioIdAndAtividadeId(participante.getId(), atividadeId)) {
            throw new RegraDeNegocioException("Você já está inscrito nesta atividade.");
        }

        // RN05: impede inscrição quando a capacidade máxima de vagas da atividade já foi atingida
        long inscritosAtuais = inscricaoRepository.countByAtividadeId(atividadeId);
        if (inscritosAtuais >= atividade.getVagas()) {
            throw new RegraDeNegocioException("Não há vagas disponíveis para esta atividade.");
        }

        // EX02: impede inscrição quando o participante já está inscrito em atividade com horário sobreposto
        boolean possuiConflitoHorario = inscricaoRepository
                .existsByUsuarioIdAndAtividadeInicioLessThanAndAtividadeFimGreaterThan(
                        participante.getId(),
                        atividade.getFim(),
                        atividade.getInicio()
                );
        if (possuiConflitoHorario) {
            throw new RegraDeNegocioException(
                    "Conflito de horário: você já está inscrito em outra atividade nesse mesmo período."
            );
        }

        Inscricao novaInscricao = new Inscricao(participante, atividade);
        try {
            return inscricaoRepository.save(novaInscricao);
        } catch (DataIntegrityViolationException ex) {
            // Proteção extra contra concorrência caso duas requisições simultâneas atinjam a constraint única do banco
            throw new RegraDeNegocioException("Você já está inscrito nesta atividade.");
        }
    }

    // Cancela a inscrição do participante autenticado aplicando RS06 (propriedade) e RN06 (prazo antes do início)
    @Transactional
    public void cancelar(Long inscricaoId, String emailParticipante) {
        // RS06: resolve o usuário autenticado a partir da sessão
        Usuario participante = buscarUsuarioAutenticado(emailParticipante);

        Inscricao inscricao = inscricaoRepository.findById(inscricaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição não encontrada."));

        // RS06: participante só pode cancelar a própria inscrição (tentar cancelar de terceiros resulta em 403)
        if (!inscricao.getUsuario().getId().equals(participante.getId())) {
            throw new AccessDeniedException("Você não tem permissão para cancelar a inscrição de outro participante.");
        }

        // RN06: o cancelamento só é permitido estritamente antes do horário de início da atividade
        if (!podeCancelar(inscricao)) {
            throw new RegraDeNegocioException(
                    "Não é possível cancelar a inscrição após o início da atividade."
            );
        }

        inscricaoRepository.delete(inscricao);
    }

    // RS06: lista apenas as inscrições pertencentes ao participante autenticado ("Minhas inscrições" - RF13)
    @Transactional(readOnly = true)
    public List<Inscricao> listarMinhasInscricoes(String emailParticipante) {
        Usuario participante = buscarUsuarioAutenticado(emailParticipante);
        return inscricaoRepository.findByUsuarioIdOrderByDataHoraDesc(participante.getId());
    }

    // RS06 + RF13: lista as inscrições do participante já com flags de cancelamento (RN06) e certificado (RN07) prontas para a view
    @Transactional(readOnly = true)
    public List<MinhaInscricaoResumo> listarMinhasInscricoesResumo(String emailParticipante) {
        List<Inscricao> inscricoes = listarMinhasInscricoes(emailParticipante);
        return inscricoes.stream()
                .map(inscricao -> {
                    // Inicializa associações LAZY dentro da transação para exibição segura no Thymeleaf
                    Atividade atividade = inscricao.getAtividade();
                    StatusEvento statusEvento = atividade.getEvento().getStatus();
                    atividade.getEvento().getTitulo();

                    boolean podeCancelar = podeCancelar(inscricao);
                    boolean certificadoDisponivel = inscricao.isPresente() && statusEvento == StatusEvento.ENCERRADO;
                    return new MinhaInscricaoResumo(inscricao, podeCancelar, certificadoDisponivel);
                })
                .toList();
    }

    // Calcula vagas restantes de uma atividade com base na capacidade total e inscrições registradas (RF10 / RN05)
    @Transactional(readOnly = true)
    public long calcularVagasRestantes(Atividade atividade) {
        long inscritos = inscricaoRepository.countByAtividadeId(atividade.getId());
        return Math.max(0L, atividade.getVagas() - inscritos);
    }

    // Verifica se o participante autenticado já está inscrito em determinada atividade (apoio à tela de detalhes)
    @Transactional(readOnly = true)
    public boolean isUsuarioInscrito(String emailParticipante, Long atividadeId) {
        if (emailParticipante == null || emailParticipante.isBlank()) {
            return false;
        }
        return usuarioRepository.findByEmail(emailParticipante)
                .map(usuario -> inscricaoRepository.existsByUsuarioIdAndAtividadeId(usuario.getId(), atividadeId))
                .orElse(false);
    }

    // Regra auxiliar de RN06: retorna true apenas enquanto o horário atual for anterior ao início da atividade
    public boolean podeCancelar(Inscricao inscricao) {
        return LocalDateTime.now().isBefore(inscricao.getAtividade().getInicio());
    }

    // Busca e valida o usuário autenticado a partir do e-mail da sessão de segurança (RS06 + matriz de acesso)
    private Usuario buscarUsuarioAutenticado(String emailParticipante) {
        if (emailParticipante == null || emailParticipante.isBlank()) {
            throw new AccessDeniedException("É necessário estar autenticado para realizar esta operação.");
        }
        Usuario usuario = usuarioRepository.findByEmail(emailParticipante)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));
        if (!usuario.isAtivo()) {
            throw new AccessDeniedException("Sua conta está inativa.");
        }
        // Defesa em profundidade (Matriz de acesso): apenas ROLE_PARTICIPANTE pode se inscrever/cancelar/ver inscrições
        boolean possuiPerfilParticipante = usuario.getPerfis().stream()
                .anyMatch(perfil -> ROLE_PARTICIPANTE.equals(perfil.getNome()));
        if (!possuiPerfilParticipante) {
            throw new AccessDeniedException("Apenas participantes podem realizar esta operação.");
        }
        return usuario;
    }
}
