package br.edu.ifce.eventif;

import br.edu.ifce.eventif.config.DataLoader;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void deveExigirAutenticacaoParaRotasAdmin() throws Exception {
        mockMvc.perform(get("/admin/categorias"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "participante@eventif.edu.br", roles = "PARTICIPANTE")
    void deveRetornar403QuandoParticipanteAcessaAdmin() throws Exception {
        mockMvc.perform(get("/admin/categorias")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/usuarios")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "organizador@eventif.edu.br", roles = "ORGANIZADOR")
    void deveRetornar403QuandoOrganizadorAcessaAdmin() throws Exception {
        mockMvc.perform(get("/admin/categorias")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/usuarios")).andExpect(status().isForbidden());
    }

    @Test
    void deveRenderizarTelasDeLoginECadastroComLayoutBase() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Entrar na sua conta")))
                .andExpect(content().string(containsString("EventIF")));

        mockMvc.perform(get("/cadastro"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Criar conta de participante")))
                .andExpect(content().string(containsString("EventIF")));
    }

    @Test
    @WithMockUser(username = "admin@eventif.edu.br", roles = "ADMIN")
    void deveExecutarCrudDeCategoriasComValidacoes() throws Exception {
        // Listagem e formulário de criação
        mockMvc.perform(get("/admin/categorias"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Gerenciar Categorias")));

        mockMvc.perform(get("/admin/categorias/nova"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nova Categoria")));

        // Nome duplicado (case-insensitive) deve reexibir formulário com erro no campo nome
        mockMvc.perform(post("/admin/categorias")
                        .with(csrf())
                        .param("nome", "tecnologia"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/categoria-form"))
                .andExpect(model().attributeHasFieldErrors("categoriaForm", "nome"));

        // Criação válida
        mockMvc.perform(post("/admin/categorias")
                        .with(csrf())
                        .param("nome", "Pesquisa Aplicada"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categorias"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        entityManager.flush();
        entityManager.clear();

        Categoria criada = categoriaRepository.findByNomeIgnoreCase("Pesquisa Aplicada").orElseThrow();

        // Edição
        mockMvc.perform(get("/admin/categorias/" + criada.getId() + "/editar"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Editar Categoria")));

        mockMvc.perform(post("/admin/categorias/" + criada.getId() + "/editar")
                        .with(csrf())
                        .param("nome", "Pesquisa e Extensão"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categorias"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        entityManager.flush();
        entityManager.clear();
        assertTrue(categoriaRepository.findByNomeIgnoreCase("Pesquisa e Extensão").isPresent());

        // Exclusão de categoria em uso (Tecnologia possui eventos) deve ser bloqueada com mensagemErro
        Categoria tecnologia = categoriaRepository.findByNomeIgnoreCase("Tecnologia").orElseThrow();
        mockMvc.perform(post("/admin/categorias/" + tecnologia.getId() + "/excluir").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categorias"))
                .andExpect(flash().attributeExists("mensagemErro"));

        // Exclusão de categoria sem eventos deve funcionar
        mockMvc.perform(post("/admin/categorias/" + criada.getId() + "/excluir").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categorias"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        entityManager.flush();
        entityManager.clear();
        assertFalse(categoriaRepository.existsById(criada.getId()));
    }

    @Test
    @WithMockUser(username = "admin@eventif.edu.br", roles = "ADMIN")
    void deveListarUsuariosEConcederERevogarPapelOrganizador() throws Exception {
        mockMvc.perform(get("/admin/usuarios"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Gerenciar Usuários")))
                .andExpect(content().string(containsString("participante@eventif.edu.br")));

        Usuario participante = usuarioRepository.findByEmail("participante@eventif.edu.br").orElseThrow();

        // Conceder ROLE_ORGANIZADOR
        mockMvc.perform(post("/admin/usuarios/" + participante.getId() + "/conceder-organizador").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/usuarios"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        entityManager.flush();
        entityManager.clear();

        Usuario aposConceder = usuarioRepository.findById(participante.getId()).orElseThrow();
        assertTrue(aposConceder.getPerfis().stream()
                .anyMatch(p -> DataLoader.ROLE_ORGANIZADOR.equals(p.getNome())));

        // Revogar ROLE_ORGANIZADOR
        mockMvc.perform(post("/admin/usuarios/" + participante.getId() + "/revogar-organizador").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/usuarios"))
                .andExpect(flash().attributeExists("mensagemSucesso"));

        entityManager.flush();
        entityManager.clear();

        Usuario aposRevogar = usuarioRepository.findById(participante.getId()).orElseThrow();
        assertFalse(aposRevogar.getPerfis().stream()
                .anyMatch(p -> DataLoader.ROLE_ORGANIZADOR.equals(p.getNome())));
        assertTrue(aposRevogar.getPerfis().stream()
                .anyMatch(p -> DataLoader.ROLE_PARTICIPANTE.equals(p.getNome())));
    }
}
