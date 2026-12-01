package br.edu.ifce.eventif;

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
import br.edu.ifce.eventif.service.CatalogoService;
import br.edu.ifce.eventif.service.CertificadoService;
import br.edu.ifce.eventif.service.InscricaoService;
import br.edu.ifce.eventif.service.dto.DadosCertificado;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrganizadorFlowIntegrationTest {

    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DATETIME_LOCAL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private AtividadeRepository atividadeRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private InscricaoRepository inscricaoRepository;

    @Autowired
    private CatalogoService catalogoService;

    @Autowired
    private InscricaoService inscricaoService;

    @Autowired
    private CertificadoService certificadoService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void deveExigirAutenticacaoParaRotasDoOrganizador() throws Exception {
        mockMvc.perform(get("/organizador/eventos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "participante@eventif.edu.br", roles = "PARTICIPANTE")
    void deveRetornar403QuandoParticipanteAcessaOrganizador() throws Exception {
        mockMvc.perform(get("/organizador/eventos"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@eventif.edu.br", roles = "ADMIN")
    void deveRetornar403QuandoAdminAcessaOrganizador() throws Exception {
        mockMvc.perform(get("/organizador/eventos"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "organizador@eventif.edu.br", roles = "ORGANIZADOR")
    void deveRetornar403AoAcessarOuAlterarRecursoDeOutroOrganizador() throws Exception {
        Usuario org1 = usuarioRepository.findByEmail("organizador@eventif.edu.br").orElseThrow();
        Usuario org2 = usuarioRepository.findByEmail("organizador2@eventif.edu.br").orElseThrow();

        Evento ev1 = eventoRepository.findByOrganizadorIdOrderByDataInicioDescIdDesc(org1.getId()).getFirst();
        Evento ev2 = eventoRepository.findByOrganizadorIdOrderByDataInicioDescIdDesc(org2.getId()).getFirst();
        Atividade at2 = atividadeRepository.findByEventoIdOrderByInicioAsc(ev2.getId()).getFirst();

        LocalDate inicio = LocalDate.now().plusDays(15);
        LocalDate fim = inicio.plusDays(1);

        mockMvc.perform(get("/organizador/eventos/" + ev2.getId() + "/editar"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/organizador/eventos/" + ev2.getId() + "/editar")
                        .with(csrf())
                        .param("titulo", "Alteração Indevida")
                        .param("descricao", "Desc")
                        .param("local", "Local")
                        .param("dataInicio", inicio.format(ISO_DATE))
                        .param("dataFim", fim.format(ISO_DATE))
                        .param("categoriaId", ev2.getCategoria().getId().toString()))
                .andExpect(status().isForbidden());

        // Formulário inválido em evento de outro organizador também deve retornar 403
        mockMvc.perform(post("/organizador/eventos/" + ev2.getId() + "/editar")
                        .with(csrf())
                        .param("titulo", ""))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/organizador/eventos/" + ev2.getId() + "/publicar").with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/organizador/eventos/" + ev2.getId() + "/encerrar").with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/organizador/eventos/" + ev2.getId() + "/excluir").with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/organizador/eventos/" + ev2.getId() + "/atividades"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/organizador/eventos/" + ev2.getId() + "/atividades/nova"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/organizador/eventos/" + ev2.getId() + "/atividades")
                        .with(csrf())
                        .param("titulo", "Atividade Indevida")
                        .param("tipo", "PALESTRA")
                        .param("ministrante", "Instrutor")
                        .param("inicio", ev2.getDataInicio().atTime(9, 0).format(DATETIME_LOCAL))
                        .param("fim", ev2.getDataInicio().atTime(11, 0).format(DATETIME_LOCAL))
                        .param("cargaHoraria", "2")
                        .param("vagas", "20"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/organizador/eventos/" + ev2.getId() + "/atividades/" + at2.getId() + "/editar"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/organizador/eventos/" + ev2.getId() + "/atividades/" + at2.getId() + "/editar")
                        .with(csrf())
                        .param("titulo", "Atividade Indevida")
                        .param("tipo", "OFICINA")
                        .param("ministrante", "Instrutor")
                        .param("inicio", ev2.getDataInicio().atTime(9, 0).format(DATETIME_LOCAL))
                        .param("fim", ev2.getDataInicio().atTime(11, 0).format(DATETIME_LOCAL))
                        .param("cargaHoraria", "2")
                        .param("vagas", "20"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/organizador/eventos/" + ev2.getId() + "/atividades/" + at2.getId() + "/excluir")
                        .with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/organizador/eventos/" + ev2.getId() + "/atividades/" + at2.getId() + "/inscritos"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/organizador/eventos/" + ev2.getId() + "/atividades/" + at2.getId() + "/presenca")
                        .with(csrf()))
                .andExpect(status().isForbidden());

        // IDOR cruzado: evento próprio + atividade de outro organizador
        mockMvc.perform(get("/organizador/eventos/" + ev1.getId() + "/atividades/" + at2.getId() + "/inscritos"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "organizador@eventif.edu.br", roles = "ORGANIZADOR")
    void deveRenderizarTodasAsTelasDoOrganizadorSemErrosThymeleaf() throws Exception {
        Usuario org1 = usuarioRepository.findByEmail("organizador@eventif.edu.br").orElseThrow();
        Evento ev1 = eventoRepository.findByOrganizadorIdOrderByDataInicioDescIdDesc(org1.getId()).stream()
                .filter(e -> e.getStatus() == StatusEvento.PUBLICADO)
                .findFirst()
                .orElseThrow();
        Atividade at1 = atividadeRepository.findByEventoIdOrderByInicioAsc(ev1.getId()).getFirst();

        mockMvc.perform(get("/organizador/eventos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Meus Eventos")));

        mockMvc.perform(get("/organizador/eventos/novo"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Novo Evento")));

        mockMvc.perform(get("/organizador/eventos/" + ev1.getId() + "/editar"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Editar Evento")));

        mockMvc.perform(get("/organizador/eventos/" + ev1.getId() + "/atividades"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nova Atividade")));

        mockMvc.perform(get("/organizador/eventos/" + ev1.getId() + "/atividades/nova"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nova Atividade")));

        mockMvc.perform(get("/organizador/eventos/" + ev1.getId() + "/atividades/" + at1.getId() + "/editar"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Editar Atividade")));

        mockMvc.perform(get("/organizador/eventos/" + ev1.getId() + "/atividades/" + at1.getId() + "/inscritos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Presentes confirmados")));
    }

    @Test
    @WithMockUser(username = "organizador@eventif.edu.br", roles = "ORGANIZADOR")
    void deveExecutarCicloCompletoDoOrganizadorEIntegrarComCatalogoECertificado() throws Exception {
        Categoria categoria = categoriaRepository.findAllByOrderByNomeAsc().getFirst();
        LocalDate dataInicio = LocalDate.now().plusDays(40);
        LocalDate dataFim = dataInicio.plusDays(2);
        String tituloEvento = "Evento Integração Ciclo Completo";

        // 1. Criação em RASCUNHO (não aparece no catálogo público)
        mockMvc.perform(post("/organizador/eventos")
                        .with(csrf())
                        .param("titulo", tituloEvento)
                        .param("descricao", "Descrição de integração completa")
                        .param("local", "Campus Fortaleza")
                        .param("dataInicio", dataInicio.format(ISO_DATE))
                        .param("dataFim", dataFim.format(ISO_DATE))
                        .param("categoriaId", categoria.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/organizador/eventos"));

        entityManager.flush();
        entityManager.clear();

        Evento evento = eventoRepository.findAll().stream()
                .filter(e -> tituloEvento.equals(e.getTitulo()))
                .findFirst()
                .orElseThrow();
        assertEquals(StatusEvento.RASCUNHO, evento.getStatus());

        List<Evento> publicadosAntes = catalogoService
                .listarEventosPublicados(null, PageRequest.of(0, 50))
                .getContent();
        assertFalse(publicadosAntes.stream().anyMatch(e -> e.getId().equals(evento.getId())));

        // 2. RN02: atividade fora do período do evento deve falhar e reexibir o formulário
        mockMvc.perform(post("/organizador/eventos/" + evento.getId() + "/atividades")
                        .with(csrf())
                        .param("titulo", "Atividade Inválida")
                        .param("tipo", "PALESTRA")
                        .param("ministrante", "Ministrante")
                        .param("inicio", dataInicio.minusDays(1).atTime(9, 0).format(DATETIME_LOCAL))
                        .param("fim", dataInicio.minusDays(1).atTime(11, 0).format(DATETIME_LOCAL))
                        .param("cargaHoraria", "2")
                        .param("vagas", "30"))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/atividade-form"))
                .andExpect(model().attributeExists("mensagemErro"));

        // 3. Criação de atividade válida com binding yyyy-MM-dd'T'HH:mm
        mockMvc.perform(post("/organizador/eventos/" + evento.getId() + "/atividades")
                        .with(csrf())
                        .param("titulo", "Oficina Prática Integrada")
                        .param("tipo", "OFICINA")
                        .param("ministrante", "Prof. Integração")
                        .param("inicio", dataInicio.atTime(9, 0).format(DATETIME_LOCAL))
                        .param("fim", dataInicio.atTime(12, 0).format(DATETIME_LOCAL))
                        .param("cargaHoraria", "3")
                        .param("vagas", "25"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/organizador/eventos/" + evento.getId() + "/atividades"));

        entityManager.flush();
        entityManager.clear();

        Atividade atividade = atividadeRepository.findByEventoIdOrderByInicioAsc(evento.getId()).getFirst();

        // 4. Publicação (RASCUNHO -> PUBLICADO) passa a aparecer no catálogo
        mockMvc.perform(post("/organizador/eventos/" + evento.getId() + "/publicar").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/organizador/eventos"));

        entityManager.flush();
        entityManager.clear();

        List<Evento> publicadosDepois = catalogoService
                .listarEventosPublicados(null, PageRequest.of(0, 50))
                .getContent();
        assertTrue(publicadosDepois.stream().anyMatch(e -> e.getId().equals(evento.getId())));

        // 5. Inscrição do participante + marcação e desmarcação em lote de presenças
        Inscricao inscricao = inscricaoService.inscrever(atividade.getId(), "participante@eventif.edu.br");

        mockMvc.perform(post("/organizador/eventos/" + evento.getId() + "/atividades/" + atividade.getId() + "/presenca")
                        .with(csrf())
                        .param("inscricoesPresentesIds", inscricao.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/organizador/eventos/" + evento.getId() + "/atividades/" + atividade.getId() + "/inscritos"));

        entityManager.flush();
        entityManager.clear();
        assertTrue(inscricaoRepository.findById(inscricao.getId()).orElseThrow().isPresente());

        // Todos os checkboxes desmarcados -> parâmetro omitido
        mockMvc.perform(post("/organizador/eventos/" + evento.getId() + "/atividades/" + atividade.getId() + "/presenca")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        entityManager.flush();
        entityManager.clear();
        assertFalse(inscricaoRepository.findById(inscricao.getId()).orElseThrow().isPresente());

        // Marca presença novamente e encerra o evento -> certificado disponível
        mockMvc.perform(post("/organizador/eventos/" + evento.getId() + "/atividades/" + atividade.getId() + "/presenca")
                        .with(csrf())
                        .param("inscricoesPresentesIds", inscricao.getId().toString()))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/organizador/eventos/" + evento.getId() + "/encerrar").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/organizador/eventos"));

        entityManager.flush();
        entityManager.clear();

        assertEquals(StatusEvento.ENCERRADO, eventoRepository.findById(evento.getId()).orElseThrow().getStatus());
        DadosCertificado certificado = certificadoService.gerarCertificado(evento.getId(), "participante@eventif.edu.br");
        assertEquals(3, certificado.cargaHorariaTotal());
        assertEquals(1, certificado.atividadesComPresenca().size());
    }
}
