package br.edu.ifce.eventif;

import br.edu.ifce.eventif.config.DataLoader;
import br.edu.ifce.eventif.dto.AtividadeFormDTO;
import br.edu.ifce.eventif.dto.CadastroUsuarioDTO;
import br.edu.ifce.eventif.dto.EventoFormDTO;
import br.edu.ifce.eventif.exception.EmailJaCadastradoException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import br.edu.ifce.eventif.model.enums.TipoAtividade;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import br.edu.ifce.eventif.service.InscricaoService;
import br.edu.ifce.eventif.service.OrganizadorAtividadeService;
import br.edu.ifce.eventif.service.OrganizadorEventoService;
import br.edu.ifce.eventif.service.UsuarioService;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// EX04: Testes unitários determinísticos com JUnit 5 + Mockito cobrindo RN01, RN02, RN04, RN05 e RS05
@ExtendWith(MockitoExtension.class)
class RegrasDeNegocioTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PerfilRepository perfilRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EventoRepository eventoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private AtividadeRepository atividadeRepository;

    @Mock
    private InscricaoRepository inscricaoRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @InjectMocks
    private OrganizadorEventoService organizadorEventoService;

    @InjectMocks
    private InscricaoService inscricaoService;

    @Test
    @DisplayName("RN01: Deve impedir cadastro público quando o e-mail já estiver cadastrado")
    void rn01DeveImpedirCadastroComEmailDuplicado() {
        CadastroUsuarioDTO dto = new CadastroUsuarioDTO();
        dto.setNome("Novo Participante");
        dto.setEmail("  Participante@EventIF.edu.br ");
        dto.setSenha("123456");
        dto.setConfirmacaoSenha("123456");

        when(usuarioRepository.existsByEmail("participante@eventif.edu.br")).thenReturn(true);

        assertThrows(EmailJaCadastradoException.class, () -> usuarioService.cadastrarParticipante(dto));
        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("RN01/RF01: Deve cadastrar participante ativo com BCrypt e perfil ROLE_PARTICIPANTE")
    void rn01DeveCadastrarParticipanteComSucesso() {
        CadastroUsuarioDTO dto = new CadastroUsuarioDTO();
        dto.setNome("Maria Silva");
        dto.setEmail("Maria@EventIF.edu.br");
        dto.setSenha("123456");
        dto.setConfirmacaoSenha("123456");

        Perfil perfilParticipante = new Perfil(DataLoader.ROLE_PARTICIPANTE);

        when(usuarioRepository.existsByEmail("maria@eventif.edu.br")).thenReturn(false);
        when(perfilRepository.findByNome(DataLoader.ROLE_PARTICIPANTE)).thenReturn(Optional.of(perfilParticipante));
        when(passwordEncoder.encode("123456")).thenReturn("$2a$10$hashFake");
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario salvo = usuarioService.cadastrarParticipante(dto);

        assertEquals("maria@eventif.edu.br", salvo.getEmail());
        assertEquals("$2a$10$hashFake", salvo.getSenha());
        assertTrue(salvo.isAtivo());
        assertTrue(salvo.getPerfis().contains(perfilParticipante));
    }

    @Test
    @DisplayName("RN02: Deve rejeitar evento com dataFim anterior a dataInicio")
    void rn02DeveRejeitarEventoComDataFimAnteriorADataInicio() {
        Usuario organizador = criarUsuario(1L, "organizador@eventif.edu.br");

        EventoFormDTO dto = new EventoFormDTO();
        dto.setTitulo("Evento Inválido");
        dto.setDescricao("Descrição");
        dto.setLocal("Auditório");
        dto.setDataInicio(LocalDate.of(2026, 12, 10));
        dto.setDataFim(LocalDate.of(2026, 12, 9));
        dto.setCategoriaId(1L);

        when(usuarioRepository.findByEmail("organizador@eventif.edu.br")).thenReturn(Optional.of(organizador));

        assertThrows(RegraDeNegocioException.class,
                () -> organizadorEventoService.criarEvento(dto, "organizador@eventif.edu.br"));
        verify(eventoRepository, never()).save(any());
    }

    @Test
    @DisplayName("RN02: Deve rejeitar atividade com fim <= inicio ou fora do período do evento")
    void rn02DeveRejeitarAtividadeComHorarioInvalidoOuForaDoEvento() {
        OrganizadorEventoService eventoServiceReal = new OrganizadorEventoService(
                eventoRepository, categoriaRepository, atividadeRepository, inscricaoRepository, usuarioRepository);
        OrganizadorAtividadeService atividadeService = new OrganizadorAtividadeService(
                eventoServiceReal, atividadeRepository, inscricaoRepository);

        Usuario organizador = criarUsuario(1L, "organizador@eventif.edu.br");
        Evento evento = criarEvento(10L, StatusEvento.RASCUNHO, organizador,
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));

        when(usuarioRepository.findByEmail("organizador@eventif.edu.br")).thenReturn(Optional.of(organizador));
        when(eventoRepository.findById(10L)).thenReturn(Optional.of(evento));

        // Caso 1: fim <= inicio
        AtividadeFormDTO fimIgualInicio = criarAtividadeDto(
                LocalDateTime.of(2026, 12, 10, 14, 0),
                LocalDateTime.of(2026, 12, 10, 14, 0));

        assertThrows(RegraDeNegocioException.class,
                () -> atividadeService.criarAtividade(10L, fimIgualInicio, "organizador@eventif.edu.br"));

        // Caso 2: atividade fora do período do evento (após dataFim)
        AtividadeFormDTO foraDoPeriodo = criarAtividadeDto(
                LocalDateTime.of(2026, 12, 13, 9, 0),
                LocalDateTime.of(2026, 12, 13, 11, 0));

        assertThrows(RegraDeNegocioException.class,
                () -> atividadeService.criarAtividade(10L, foraDoPeriodo, "organizador@eventif.edu.br"));

        verify(atividadeRepository, never()).save(any());
    }

    @Test
    @DisplayName("RS05: Deve lançar AccessDeniedException quando organizador tentar editar ou encerrar evento de outro organizador")
    void rs05DeveLancarAccessDeniedAoManipularEventoDeOutroOrganizador() {
        Usuario invasor = criarUsuario(1L, "organizador1@eventif.edu.br");
        Usuario dono = criarUsuario(2L, "organizador2@eventif.edu.br");
        Evento eventoDeOutro = criarEvento(99L, StatusEvento.PUBLICADO, dono,
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));

        EventoFormDTO formEdicao = new EventoFormDTO();
        formEdicao.setTitulo("Tentativa de Edição");
        formEdicao.setDescricao("Descrição");
        formEdicao.setLocal("Local");
        formEdicao.setDataInicio(LocalDate.of(2026, 12, 10));
        formEdicao.setDataFim(LocalDate.of(2026, 12, 12));
        formEdicao.setCategoriaId(1L);

        when(usuarioRepository.findByEmail("organizador1@eventif.edu.br")).thenReturn(Optional.of(invasor));
        when(eventoRepository.findById(99L)).thenReturn(Optional.of(eventoDeOutro));

        assertThrows(AccessDeniedException.class,
                () -> organizadorEventoService.atualizarEvento(99L, formEdicao, "organizador1@eventif.edu.br"));
        assertThrows(AccessDeniedException.class,
                () -> organizadorEventoService.encerrarEvento(99L, "organizador1@eventif.edu.br"));

        verify(eventoRepository, never()).save(any());
    }

    @Test
    @DisplayName("RN04: Deve impedir inscrição duplicada do mesmo participante na mesma atividade")
    void rn04DeveImpedirInscricaoDuplicada() {
        Usuario participante = criarUsuario(5L, "participante@eventif.edu.br");
        participante.getPerfis().add(new Perfil(DataLoader.ROLE_PARTICIPANTE));
        Usuario dono = criarUsuario(2L, "organizador@eventif.edu.br");
        Evento evento = criarEvento(10L, StatusEvento.PUBLICADO, dono,
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));
        Atividade atividade = criarAtividade(20L, evento, 30);

        when(usuarioRepository.findByEmail("participante@eventif.edu.br")).thenReturn(Optional.of(participante));
        when(atividadeRepository.findById(20L)).thenReturn(Optional.of(atividade));
        when(inscricaoRepository.existsByUsuarioIdAndAtividadeId(5L, 20L)).thenReturn(true);

        assertThrows(RegraDeNegocioException.class,
                () -> inscricaoService.inscrever(20L, "participante@eventif.edu.br"));
        verify(inscricaoRepository, never()).save(any());
    }

    @Test
    @DisplayName("RN05: Deve impedir inscrição quando todas as vagas da atividade estiverem preenchidas")
    void rn05DeveImpedirInscricaoQuandoNaoHouverVagas() {
        Usuario participante = criarUsuario(5L, "participante@eventif.edu.br");
        participante.getPerfis().add(new Perfil(DataLoader.ROLE_PARTICIPANTE));
        Usuario dono = criarUsuario(2L, "organizador@eventif.edu.br");
        Evento evento = criarEvento(10L, StatusEvento.PUBLICADO, dono,
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));
        Atividade atividade = criarAtividade(20L, evento, 20);

        when(usuarioRepository.findByEmail("participante@eventif.edu.br")).thenReturn(Optional.of(participante));
        when(atividadeRepository.findById(20L)).thenReturn(Optional.of(atividade));
        when(inscricaoRepository.existsByUsuarioIdAndAtividadeId(5L, 20L)).thenReturn(false);
        when(inscricaoRepository.countByAtividadeId(20L)).thenReturn(20L);

        assertThrows(RegraDeNegocioException.class,
                () -> inscricaoService.inscrever(20L, "participante@eventif.edu.br"));
        verify(inscricaoRepository, never()).save(any());
    }

    @Test
    @DisplayName("EX02: Deve impedir inscrição quando o participante já estiver inscrito em atividade com horário sobreposto")
    void ex02DeveImpedirInscricaoEmAtividadesComHorariosSobrepostos() {
        Usuario participante = criarUsuario(5L, "participante@eventif.edu.br");
        participante.getPerfis().add(new Perfil(DataLoader.ROLE_PARTICIPANTE));
        Usuario dono = criarUsuario(2L, "organizador@eventif.edu.br");
        Evento evento = criarEvento(10L, StatusEvento.PUBLICADO, dono,
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));
        Atividade atividade = criarAtividade(20L, evento, 30);

        when(usuarioRepository.findByEmail("participante@eventif.edu.br")).thenReturn(Optional.of(participante));
        when(atividadeRepository.findById(20L)).thenReturn(Optional.of(atividade));
        when(inscricaoRepository.existsByUsuarioIdAndAtividadeId(5L, 20L)).thenReturn(false);
        when(inscricaoRepository.countByAtividadeId(20L)).thenReturn(5L);
        when(inscricaoRepository.existsByUsuarioIdAndAtividadeInicioLessThanAndAtividadeFimGreaterThan(
                5L, atividade.getFim(), atividade.getInicio())).thenReturn(true);

        assertThrows(RegraDeNegocioException.class,
                () -> inscricaoService.inscrever(20L, "participante@eventif.edu.br"));
        verify(inscricaoRepository, never()).save(any());
    }

    private Usuario criarUsuario(Long id, String email) {
        Usuario usuario = new Usuario("Usuário Teste", email, "$2a$10$hash", true);
        usuario.setId(id);
        return usuario;
    }

    private Evento criarEvento(Long id, StatusEvento status, Usuario organizador, LocalDate inicio, LocalDate fim) {
        Categoria categoria = new Categoria("Tecnologia");
        categoria.setId(1L);
        Evento evento = new Evento();
        evento.setId(id);
        evento.setTitulo("Evento Teste");
        evento.setDescricao("Descrição");
        evento.setLocal("Campus Fortaleza");
        evento.setDataInicio(inicio);
        evento.setDataFim(fim);
        evento.setStatus(status);
        evento.setCategoria(categoria);
        evento.setOrganizador(organizador);
        return evento;
    }

    private Atividade criarAtividade(Long id, Evento evento, int vagas) {
        Atividade atividade = new Atividade();
        atividade.setId(id);
        atividade.setTitulo("Oficina Teste");
        atividade.setTipo(TipoAtividade.OFICINA);
        atividade.setMinistrante("Ministrante");
        atividade.setInicio(evento.getDataInicio().atTime(9, 0));
        atividade.setFim(evento.getDataInicio().atTime(12, 0));
        atividade.setCargaHoraria(3);
        atividade.setVagas(vagas);
        atividade.setEvento(evento);
        return atividade;
    }

    private AtividadeFormDTO criarAtividadeDto(LocalDateTime inicio, LocalDateTime fim) {
        AtividadeFormDTO dto = new AtividadeFormDTO();
        dto.setTitulo("Atividade Teste");
        dto.setTipo(TipoAtividade.PALESTRA);
        dto.setMinistrante("Ministrante");
        dto.setInicio(inicio);
        dto.setFim(fim);
        dto.setCargaHoraria(2);
        dto.setVagas(30);
        return dto;
    }
}
