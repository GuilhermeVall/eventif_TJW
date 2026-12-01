package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.service.CatalogoService;
import br.edu.ifce.eventif.service.dto.EventoDetalhes;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

// Controller MVC fino responsável pelo catálogo público paginado (RF09) e tela de detalhes do evento (RF10)
@Controller
public class CatalogoController {

    private final CatalogoService catalogoService;

    // Injeção de dependência via construtor; delega todas as regras para CatalogoService (RT01)
    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // RF09 (Tela 1): página inicial pública com eventos PUBLICADOS, paginação (Pageable) e filtro opcional por categoria
    @GetMapping({"/", "/eventos"})
    public String listarEventos(
            @RequestParam(name = "categoriaId", required = false) Long categoriaId,
            @PageableDefault(size = 6, sort = "dataInicio") Pageable pageable,
            Model model
    ) {
        Page<Evento> eventosPage = catalogoService.listarEventosPublicados(categoriaId, pageable);

        model.addAttribute("eventosPage", eventosPage);
        model.addAttribute("categorias", catalogoService.listarCategorias());
        model.addAttribute("categoriaSelecionadaId", categoriaId);

        return "eventos/catalogo";
    }

    // RF10 (Tela 2): página de detalhes de um evento PUBLICADO, listando atividades e vagas restantes
    @GetMapping("/eventos/{id}")
    public String detalharEvento(
            @PathVariable("id") Long id,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        // RS06: identifica o usuário autenticado (se houver) exclusivamente pelo Principal da sessão
        String emailUsuario = (principal != null) ? principal.getName() : null;

        try {
            EventoDetalhes detalhes = catalogoService.buscarDetalhesEventoPublicado(id, emailUsuario);
            model.addAttribute("detalhes", detalhes);
            model.addAttribute("evento", detalhes.evento());
            model.addAttribute("atividades", detalhes.atividades());
            return "eventos/detalhes";
        } catch (RecursoNaoEncontradoException ex) {
            // RI03: redireciona com mensagem amigável via flash attribute sem expor stacktrace
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/eventos";
        }
    }
}
