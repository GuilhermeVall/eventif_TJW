package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.EventoFormDTO;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.service.OrganizadorEventoService;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Controller MVC fino para o CRUD e transições de status de eventos próprios do organizador (RF05, RF06, RS05)
@Controller
@RequestMapping("/organizador/eventos")
public class OrganizadorEventoController {

    private final OrganizadorEventoService organizadorEventoService;

    public OrganizadorEventoController(OrganizadorEventoService organizadorEventoService) {
        this.organizadorEventoService = organizadorEventoService;
    }

    // Tela 6: lista apenas os eventos do organizador autenticado
    @GetMapping
    public String listarEventos(Authentication authentication, Model model) {
        model.addAttribute("eventos", organizadorEventoService.listarMeusEventos(authentication.getName()));
        return "organizador/eventos";
    }

    // Tela 7 (criação): exibe formulário vazio com categorias disponíveis
    @GetMapping("/novo")
    public String exibirFormularioCriacao(Model model) {
        prepararModeloFormulario(model, new EventoFormDTO(), null, false);
        return "organizador/evento-form";
    }

    // RF05: cria evento em RASCUNHO após validar Bean Validation e RN02
    @PostMapping
    public String criarEvento(
            @Valid @ModelAttribute("eventoForm") EventoFormDTO eventoForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepararModeloFormulario(model, eventoForm, null, false);
            return "organizador/evento-form";
        }

        try {
            Evento evento = organizadorEventoService.criarEvento(eventoForm, authentication.getName());
            redirectAttributes.addFlashAttribute(
                    "mensagemSucesso",
                    "Evento '" + evento.getTitulo() + "' criado como rascunho."
            );
            return "redirect:/organizador/eventos";
        } catch (RegraDeNegocioException | RecursoNaoEncontradoException ex) {
            model.addAttribute("mensagemErro", ex.getMessage());
            prepararModeloFormulario(model, eventoForm, null, false);
            return "organizador/evento-form";
        }
    }

    // Tela 7 (edição): carrega dados do evento próprio (AccessDeniedException propaga HTTP 403)
    @GetMapping("/{id}/editar")
    public String exibirFormularioEdicao(
            @PathVariable("id") Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            EventoFormDTO eventoForm = organizadorEventoService.prepararFormularioEdicao(id, authentication.getName());
            prepararModeloFormulario(model, eventoForm, id, true);
            return "organizador/evento-form";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/organizador/eventos";
        }
    }

    // RF05: atualiza evento próprio (AccessDeniedException não é capturada para retornar HTTP 403)
    @PostMapping("/{id}/editar")
    public String atualizarEvento(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("eventoForm") EventoFormDTO eventoForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            try {
                // RS05: valida ownership mesmo quando há erros de validação no formulário
                organizadorEventoService.buscarEventoDoOrganizador(id, authentication.getName());
                prepararModeloFormulario(model, eventoForm, id, true);
                return "organizador/evento-form";
            } catch (RecursoNaoEncontradoException ex) {
                redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
                return "redirect:/organizador/eventos";
            }
        }

        try {
            organizadorEventoService.atualizarEvento(id, eventoForm, authentication.getName());
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Evento atualizado com sucesso.");
            return "redirect:/organizador/eventos";
        } catch (RegraDeNegocioException ex) {
            model.addAttribute("mensagemErro", ex.getMessage());
            prepararModeloFormulario(model, eventoForm, id, true);
            return "organizador/evento-form";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/organizador/eventos";
        }
    }

    // RF06: publica evento próprio (RASCUNHO -> PUBLICADO); AccessDeniedException retorna HTTP 403
    @PostMapping("/{id}/publicar")
    public String publicarEvento(
            @PathVariable("id") Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            organizadorEventoService.publicarEvento(id, authentication.getName());
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Evento publicado com sucesso!");
        } catch (RegraDeNegocioException | RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
        }
        return "redirect:/organizador/eventos";
    }

    // RF06: encerra evento próprio (PUBLICADO -> ENCERRADO); AccessDeniedException retorna HTTP 403
    @PostMapping("/{id}/encerrar")
    public String encerrarEvento(
            @PathVariable("id") Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            organizadorEventoService.encerrarEvento(id, authentication.getName());
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Evento encerrado com sucesso!");
        } catch (RegraDeNegocioException | RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
        }
        return "redirect:/organizador/eventos";
    }

    // RF05: exclui evento próprio (apenas rascunho sem inscritos); AccessDeniedException retorna HTTP 403
    @PostMapping("/{id}/excluir")
    public String excluirEvento(
            @PathVariable("id") Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            organizadorEventoService.excluirEvento(id, authentication.getName());
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Evento excluído com sucesso.");
        } catch (RegraDeNegocioException | RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
        }
        return "redirect:/organizador/eventos";
    }

    private void prepararModeloFormulario(Model model, EventoFormDTO eventoForm, Long eventoId, boolean modoEdicao) {
        model.addAttribute("eventoForm", eventoForm);
        model.addAttribute("eventoId", eventoId);
        model.addAttribute("modoEdicao", modoEdicao);
        model.addAttribute("categorias", organizadorEventoService.listarCategorias());
    }
}
