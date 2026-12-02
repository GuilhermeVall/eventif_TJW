package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import br.edu.ifce.eventif.service.dto.DadosCertificado;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Camada de serviço responsável pela elegibilidade e montagem dos dados do certificado (RN07, RF14 e RS06)
@Service
public class CertificadoService {

    private static final String ROLE_PARTICIPANTE = "ROLE_PARTICIPANTE";

    private final EventoRepository eventoRepository;
    private final InscricaoRepository inscricaoRepository;
    private final UsuarioRepository usuarioRepository;

    // Injeção de dependências via construtor
    public CertificadoService(
            EventoRepository eventoRepository,
            InscricaoRepository inscricaoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.eventoRepository = eventoRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Valida RN07 e monta os dados do certificado imprimível do participante autenticado para um evento
    @Transactional(readOnly = true)
    public DadosCertificado gerarCertificado(Long eventoId, String emailParticipante) {
        // RS06: o certificado é sempre emitido para o usuário autenticado na sessão
        Usuario participante = buscarUsuarioAutenticado(emailParticipante);

        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));

        // RN07 (parte 1): o certificado só existe para eventos com status ENCERRADO
        if (evento.getStatus() != StatusEvento.ENCERRADO) {
            throw new RegraDeNegocioException(
                    "O certificado só fica disponível após o encerramento do evento."
            );
        }

        // Inicializa associações LAZY exibidas no cabeçalho/rodapé do certificado imprimível
        evento.getCategoria().getNome();
        evento.getOrganizador().getNome();

        // RN07 (parte 2): exige presença confirmada (presente == true) em pelo menos uma atividade do evento
        List<Inscricao> inscricoesComPresenca = inscricaoRepository
                .findByUsuarioIdAndAtividadeEventoIdAndPresenteTrue(participante.getId(), eventoId);

        if (inscricoesComPresenca.isEmpty()) {
            throw new RegraDeNegocioException(
                    "Certificado indisponível: é necessário ter presença confirmada em pelo menos uma atividade deste evento."
            );
        }

        // Extrai as atividades com presença e soma suas cargas horárias em horas
        List<Atividade> atividadesComPresenca = inscricoesComPresenca.stream()
                .map(Inscricao::getAtividade)
                .toList();

        int cargaHorariaTotal = atividadesComPresenca.stream()
                .mapToInt(Atividade::getCargaHoraria)
                .sum();

        String codigoValidacao = gerarCodigoValidacao(evento.getId(), participante.getId(), cargaHorariaTotal);

        return new DadosCertificado(
                participante,
                evento,
                atividadesComPresenca,
                cargaHorariaTotal,
                codigoValidacao,
                LocalDateTime.now()
        );
    }

    // Lista os eventos encerrados em que o participante autenticado tem direito a certificado (apoio à tela "Minhas inscrições")
    @Transactional(readOnly = true)
    public List<Evento> listarEventosComCertificadoDisponivel(String emailParticipante) {
        Usuario participante = buscarUsuarioAutenticado(emailParticipante);
        List<Evento> eventos = inscricaoRepository
                .findByUsuarioIdAndPresenteTrueAndAtividadeEventoStatus(participante.getId(), StatusEvento.ENCERRADO)
                .stream()
                .map(inscricao -> inscricao.getAtividade().getEvento())
                .distinct()
                .toList();
        // Inicializa o proxy LAZY de cada evento dentro da transação antes de entregar à view Thymeleaf
        eventos.forEach(Evento::getTitulo);
        return eventos;
    }

    // Gera um código simples e legível para identificação do certificado impresso
    private String gerarCodigoValidacao(Long eventoId, Long usuarioId, int cargaHorariaTotal) {
        return String.format("EVENTIF-E%d-U%d-%dH", eventoId, usuarioId, cargaHorariaTotal);
    }

    // Busca e valida o usuário autenticado a partir do e-mail da sessão de segurança (RS06 + matriz de acesso)
    private Usuario buscarUsuarioAutenticado(String emailParticipante) {
        if (emailParticipante == null || emailParticipante.isBlank()) {
            throw new AccessDeniedException("É necessário estar autenticado para acessar seu certificado.");
        }
        Usuario usuario = usuarioRepository.findByEmail(emailParticipante)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));
        if (!usuario.isAtivo()) {
            throw new AccessDeniedException("Sua conta está inativa.");
        }
        // Defesa em profundidade (Matriz de acesso): apenas ROLE_PARTICIPANTE pode emitir certificados
        boolean possuiPerfilParticipante = usuario.getPerfis().stream()
                .anyMatch(perfil -> ROLE_PARTICIPANTE.equals(perfil.getNome()));
        if (!possuiPerfilParticipante) {
            throw new AccessDeniedException("Apenas participantes podem acessar certificados.");
        }
        return usuario;
    }
}
