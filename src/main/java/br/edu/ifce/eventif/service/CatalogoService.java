package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import br.edu.ifce.eventif.service.dto.AtividadeResumo;
import br.edu.ifce.eventif.service.dto.EventoDetalhes;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// Camada de serviço responsável pelo catálogo público paginado/filtrado (RF09) e detalhes do evento com vagas (RF10)
@Service
public class CatalogoService {

    private final EventoRepository eventoRepository;
    private final CategoriaRepository categoriaRepository;
    private final AtividadeRepository atividadeRepository;
    private final InscricaoRepository inscricaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final InscricaoService inscricaoService;

    // Injeção de dependências via construtor
    public CatalogoService(
            EventoRepository eventoRepository,
            CategoriaRepository categoriaRepository,
            AtividadeRepository atividadeRepository,
            InscricaoRepository inscricaoRepository,
            UsuarioRepository usuarioRepository,
            InscricaoService inscricaoService
    ) {
        this.eventoRepository = eventoRepository;
        this.categoriaRepository = categoriaRepository;
        this.atividadeRepository = atividadeRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.inscricaoService = inscricaoService;
    }

    // RF09: lista eventos PUBLICADOS de forma paginada, com filtro opcional por categoria
    @Transactional(readOnly = true)
    public Page<Evento> listarEventosPublicados(Long categoriaId, Pageable pageable) {
        Page<Evento> pagina = (categoriaId != null)
                ? eventoRepository.findByStatusAndCategoriaId(StatusEvento.PUBLICADO, categoriaId, pageable)
                : eventoRepository.findByStatus(StatusEvento.PUBLICADO, pageable);

        // Inicializa o nome da categoria dentro da transação para evitar LazyInitializationException na view
        pagina.forEach(evento -> evento.getCategoria().getNome());
        return pagina;
    }

    // Lista todas as categorias em ordem alfabética para popular o filtro do catálogo
    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAllByOrderByNomeAsc();
    }

    // RF10: busca detalhes de um evento PUBLICADO e monta o resumo de cada atividade com vagas restantes e status do participante
    @Transactional(readOnly = true)
    public EventoDetalhes buscarDetalhesEventoPublicado(Long eventoId, String emailUsuarioAutenticado) {
        Evento evento = eventoRepository.findByIdAndStatus(eventoId, StatusEvento.PUBLICADO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento publicado não encontrado."));

        // Inicializa associações LAZY exibidas no cabeçalho da tela de detalhes
        evento.getCategoria().getNome();
        evento.getOrganizador().getNome();

        // RS06: se houver usuário autenticado na sessão, resolve pelo e-mail para indicar inscrições já feitas
        Optional<Usuario> usuarioAutenticado = (emailUsuarioAutenticado != null && !emailUsuarioAutenticado.isBlank())
                ? usuarioRepository.findByEmail(emailUsuarioAutenticado)
                : Optional.empty();

        List<Atividade> atividades = atividadeRepository.findByEventoIdOrderByInicioAsc(eventoId);

        List<AtividadeResumo> resumos = atividades.stream()
                .map(atividade -> montarResumoAtividade(atividade, usuarioAutenticado))
                .toList();

        return new EventoDetalhes(evento, resumos);
    }

    // Monta o DTO de cada atividade calculando vagas restantes (RN05) e possibilidade de cancelamento (RN06)
    private AtividadeResumo montarResumoAtividade(Atividade atividade, Optional<Usuario> usuarioAutenticado) {
        long vagasRestantes = inscricaoService.calcularVagasRestantes(atividade);

        Optional<Inscricao> inscricaoOpt = usuarioAutenticado
                .flatMap(usuario -> inscricaoRepository.findByUsuarioIdAndAtividadeId(usuario.getId(), atividade.getId()));

        boolean usuarioInscrito = inscricaoOpt.isPresent();
        Long inscricaoId = inscricaoOpt.map(Inscricao::getId).orElse(null);
        boolean podeCancelar = inscricaoOpt.map(inscricaoService::podeCancelar).orElse(false);

        return new AtividadeResumo(atividade, vagasRestantes, usuarioInscrito, inscricaoId, podeCancelar);
    }
}
