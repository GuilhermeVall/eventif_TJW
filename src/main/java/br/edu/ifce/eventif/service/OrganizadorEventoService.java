package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.EventoFormDTO;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Camada de serviço para gestão de eventos próprios do organizador (RF05, RF06, RN02 e RS05)
@Service
public class OrganizadorEventoService {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final EventoRepository eventoRepository;
    private final CategoriaRepository categoriaRepository;
    private final AtividadeRepository atividadeRepository;
    private final InscricaoRepository inscricaoRepository;
    private final UsuarioRepository usuarioRepository;

    public OrganizadorEventoService(
            EventoRepository eventoRepository,
            CategoriaRepository categoriaRepository,
            AtividadeRepository atividadeRepository,
            InscricaoRepository inscricaoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.eventoRepository = eventoRepository;
        this.categoriaRepository = categoriaRepository;
        this.atividadeRepository = atividadeRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // RF05: lista apenas os eventos pertencentes ao organizador autenticado
    @Transactional(readOnly = true)
    public List<Evento> listarMeusEventos(String emailOrganizador) {
        Usuario organizador = buscarOrganizadorAutenticado(emailOrganizador);
        return eventoRepository.findByOrganizadorIdOrderByDataInicioDescIdDesc(organizador.getId());
    }

    // Lista categorias ordenadas alfabeticamente para popular formulários de evento
    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAllByOrderByNomeAsc();
    }

    // RS05: método centralizado de validação de existência e propriedade do evento (retorna HTTP 403 se for de terceiros)
    @Transactional(readOnly = true)
    public Evento buscarEventoDoOrganizador(Long eventoId, String emailOrganizador) {
        Usuario organizador = buscarOrganizadorAutenticado(emailOrganizador);

        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));

        if (!evento.getOrganizador().getEmail().equalsIgnoreCase(organizador.getEmail())) {
            throw new AccessDeniedException("Você não tem permissão para acessar ou alterar eventos de outro organizador.");
        }

        // Inicializa associações LAZY necessárias na camada de apresentação
        evento.getCategoria().getNome();
        evento.getOrganizador().getNome();
        return evento;
    }

    // RF05: monta o DTO preenchido para edição validando ownership (RS05)
    @Transactional(readOnly = true)
    public EventoFormDTO prepararFormularioEdicao(Long eventoId, String emailOrganizador) {
        Evento evento = buscarEventoDoOrganizador(eventoId, emailOrganizador);
        return EventoFormDTO.fromEntity(evento);
    }

    // RF05 + RN02: cria novo evento iniciando obrigatoriamente em RASCUNHO e vinculado ao organizador autenticado
    @Transactional
    public Evento criarEvento(EventoFormDTO dto, String emailOrganizador) {
        Usuario organizador = buscarOrganizadorAutenticado(emailOrganizador);
        validarDatasEvento(dto.getDataInicio(), dto.getDataFim());

        Categoria categoria = buscarCategoria(dto.getCategoriaId());

        Evento evento = new Evento();
        evento.setTitulo(dto.getTitulo().trim());
        evento.setDescricao(dto.getDescricao().trim());
        evento.setLocal(dto.getLocal().trim());
        evento.setDataInicio(dto.getDataInicio());
        evento.setDataFim(dto.getDataFim());
        evento.setStatus(StatusEvento.RASCUNHO);
        evento.setCategoria(categoria);
        evento.setOrganizador(organizador);

        return eventoRepository.save(evento);
    }

    // RF05 + RN02 + RS05: atualiza dados do evento próprio garantindo consistência com atividades já cadastradas
    @Transactional
    public Evento atualizarEvento(Long eventoId, EventoFormDTO dto, String emailOrganizador) {
        Evento evento = buscarEventoDoOrganizador(eventoId, emailOrganizador);

        if (evento.getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraDeNegocioException("Não é possível editar um evento já encerrado.");
        }

        validarDatasEvento(dto.getDataInicio(), dto.getDataFim());
        validarAtividadesDentroDoNovoPeriodo(eventoId, dto.getDataInicio(), dto.getDataFim());

        Categoria categoria = buscarCategoria(dto.getCategoriaId());

        evento.setTitulo(dto.getTitulo().trim());
        evento.setDescricao(dto.getDescricao().trim());
        evento.setLocal(dto.getLocal().trim());
        evento.setDataInicio(dto.getDataInicio());
        evento.setDataFim(dto.getDataFim());
        evento.setCategoria(categoria);

        return eventoRepository.save(evento);
    }

    // RF05 + RS05: exclui evento próprio apenas se estiver em rascunho e sem inscrições registradas
    @Transactional
    public void excluirEvento(Long eventoId, String emailOrganizador) {
        Evento evento = buscarEventoDoOrganizador(eventoId, emailOrganizador);

        if (evento.getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraDeNegocioException("Não é possível excluir um evento já encerrado.");
        }

        if (inscricaoRepository.countByAtividadeEventoId(eventoId) > 0) {
            throw new RegraDeNegocioException("Não é possível excluir um evento que já possui participantes inscritos.");
        }

        if (evento.getStatus() == StatusEvento.PUBLICADO) {
            throw new RegraDeNegocioException(
                    "Não é possível excluir um evento publicado. Apenas eventos em rascunho sem inscrições podem ser excluídos."
            );
        }

        eventoRepository.delete(evento);
    }

    // RF06 + RS05: publica evento próprio permitindo transição exclusivamente de RASCUNHO para PUBLICADO
    @Transactional
    public Evento publicarEvento(Long eventoId, String emailOrganizador) {
        Evento evento = buscarEventoDoOrganizador(eventoId, emailOrganizador);

        if (evento.getStatus() != StatusEvento.RASCUNHO) {
            throw new RegraDeNegocioException("Apenas eventos em rascunho podem ser publicados.");
        }

        evento.setStatus(StatusEvento.PUBLICADO);
        return eventoRepository.save(evento);
    }

    // RF06 + RS05: encerra evento próprio permitindo transição exclusivamente de PUBLICADO para ENCERRADO
    @Transactional
    public Evento encerrarEvento(Long eventoId, String emailOrganizador) {
        Evento evento = buscarEventoDoOrganizador(eventoId, emailOrganizador);

        if (evento.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraDeNegocioException("Apenas eventos publicados podem ser encerrados.");
        }

        evento.setStatus(StatusEvento.ENCERRADO);
        return eventoRepository.save(evento);
    }

    // RN02: garante que dataFim >= dataInicio
    private void validarDatasEvento(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null) {
            throw new RegraDeNegocioException("As datas de início e término do evento são obrigatórias.");
        }
        if (dataFim.isBefore(dataInicio)) {
            throw new RegraDeNegocioException("A data de término do evento não pode ser anterior à data de início.");
        }
    }

    // RN02: impede reduzir o intervalo do evento caso alguma atividade já cadastrada fique fora do novo período
    private void validarAtividadesDentroDoNovoPeriodo(Long eventoId, LocalDate novaDataInicio, LocalDate novaDataFim) {
        List<Atividade> atividades = atividadeRepository.findByEventoIdOrderByInicioAsc(eventoId);
        for (Atividade atividade : atividades) {
            LocalDate inicioAtividade = atividade.getInicio().toLocalDate();
            LocalDate fimAtividade = atividade.getFim().toLocalDate();
            if (inicioAtividade.isBefore(novaDataInicio) || fimAtividade.isAfter(novaDataFim)) {
                throw new RegraDeNegocioException(
                        "O novo período do evento (" + novaDataInicio.format(FORMATO_DATA)
                                + " a " + novaDataFim.format(FORMATO_DATA)
                                + ") deixa a atividade '" + atividade.getTitulo()
                                + "' fora do intervalo permitido. Ajuste as atividades primeiro."
                );
            }
        }
    }

    private Categoria buscarCategoria(Long categoriaId) {
        if (categoriaId == null) {
            throw new RegraDeNegocioException("Selecione uma categoria válida.");
        }
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));
    }

    // Resolve e valida o usuário autenticado a partir do e-mail da sessão de segurança
    Usuario buscarOrganizadorAutenticado(String emailOrganizador) {
        if (emailOrganizador == null || emailOrganizador.isBlank()) {
            throw new AccessDeniedException("É necessário estar autenticado para acessar a área do organizador.");
        }
        Usuario usuario = usuarioRepository.findByEmail(emailOrganizador.trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));
        if (!usuario.isAtivo()) {
            throw new AccessDeniedException("Sua conta está inativa.");
        }
        return usuario;
    }
}
