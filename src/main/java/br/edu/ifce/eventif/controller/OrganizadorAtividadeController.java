package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.AtividadeFormDTO;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.enums.TipoAtividade;
import br.edu.ifce.eventif.service.OrganizadorAtividadeService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Controller MVC fino para CRUD de atividades (RF07) e confirmação de presença em lote (RF08) sob /organizador/**
@Controller
@RequestMapping("/organizador/eventos/{eventoId}/atividades")
public class OrganizadorAtividadeController {

    private final OrganizadorEventoService organizadorEventoService;
    private final OrganizadorAtividadeService organizadorAtividadeService;

    public OrganizadorAtividadeController(
            OrganizadorEventoService organizadorEventoService,
            OrganizadorAtividadeService organizadorAtividadeService
    ) {
        this.organizadorEventoService = organizadorEventoService;
        this.organizadorAtividadeService = organizadorAtividadeService;
    }

    // Tela 8 (listagem): exibe resumo do evento pai e atividades com total de inscritos/vagas
    @GetMapping
    public String listarAtividades(
            @PathVariable("eventoId") Long eventoId,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String email = authentication.getName();
            Evento evento = organizadorEventoService.buscarEventoDoOrganizador(eventoId, email);
            model.addAttribute("evento", evento);
            model.addAttribute("atividades", organizadorAtividadeService.listarAtividadesResumoDoEvento(eventoId, email));
            return "organizador/atividades";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/organizador/eventos";
        }
    }

    // Tela 8 (criação): exibe formulário vazio de atividade para o evento próprio
    @GetMapping("/nova")
    public String exibirFormularioCriacao(
            @PathVariable("eventoId") Long eventoId,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Evento evento = organizadorEventoService.buscarEventoDoOrganizador(eventoId, authentication.getName());
            prepararModeloFormulario(model, evento, new AtividadeFormDTO(), null, false);
            return "organizador/atividade-form";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/organizador/eventos";
        }
    }

    // RF07: cria atividade no evento próprio validando Bean Validation e RN02 (AccessDeniedException propaga 403)
    @PostMapping
    public String criarAtividade(
            @PathVariable("eventoId") Long eventoId,
            @Valid @ModelAttribute("atividadeForm") AtividadeFormDTO atividadeForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String email = authentication.getName();

        if (bindingResult.hasErrors()) {
            try {
                Evento evento = organizadorEventoService.buscarEventoDoOrganizador(eventoId, email);
                prepararModeloFormulario(model, evento, atividadeForm, null, false);
                return "organizador/atividade-form";
            } catch (RecursoNaoEncontradoException ex) {
                redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
                return "redirect:/organizador/eventos";
            }
        }

        try {
            organizadorAtividadeService.criarAtividade(eventoId, atividadeForm, email);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Atividade criada com sucesso!");
            return "redirect:/organizador/eventos/" + eventoId + "/atividades";
        } catch (RegraDeNegocioException ex) {
            Evento evento = organizadorEventoService.buscarEventoDoOrganizador(eventoId, email);
            model.addAttribute("mensagemErro", ex.getMessage());
            prepararModeloFormulario(model, evento, atividadeForm, null, false);
            return "organizador/atividade-form";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/organizador/eventos";
        }
    }

    // Tela 8 (edição): exibe formulário preenchido da atividade própria
    @GetMapping("/{atividadeId}/editar")
    public String exibirFormularioEdicao(
            @PathVariable("eventoId") Long eventoId,
            @PathVariable("atividadeId") Long atividadeId,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Atividade atividade = organizadorAtividadeService.buscarAtividadeDoEventoDoOrganizador(
                    eventoId, atividadeId, authentication.getName());
            prepararModeloFormulario(model, atividade.getEvento(), AtividadeFormDTO.fromEntity(atividade), atividadeId, true);
            return "organizador/atividade-form";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/organizador/eventos";
        }
    }

    // RF07: atualiza atividade própria validando Bean Validation, RN02 e vagas >= inscritos
    @PostMapping("/{atividadeId}/editar")
    public String atualizarAtividade(
            @PathVariable("eventoId") Long eventoId,
            @PathVariable("atividadeId") Long atividadeId,
            @Valid @ModelAttribute("atividadeForm") AtividadeFormDTO atividadeForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String email = authentication.getName();

        if (bindingResult.hasErrors()) {
            try {
                Atividade atividade = organizadorAtividadeService.buscarAtividadeDoEventoDoOrganizador(
                        eventoId, atividadeId, email);
                prepararModeloFormulario(model, atividade.getEvento(), atividadeForm, atividadeId, true);
                return "organizador/atividade-form";
            } catch (RecursoNaoEncontradoException ex) {
                redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
                return "redirect:/organizador/eventos";
            }
        }

        try {
            organizadorAtividadeService.atualizarAtividade(eventoId, atividadeId, atividadeForm, email);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Atividade atualizada com sucesso!");
            return "redirect:/organizador/eventos/" + eventoId + "/atividades";
        } catch (RegraDeNegocioException ex) {
            Evento evento = organizadorEventoService.buscarEventoDoOrganizador(eventoId, email);
            model.addAttribute("mensagemErro", ex.getMessage());
            prepararModeloFormulario(model, evento, atividadeForm, atividadeId, true);
            return "organizador/atividade-form";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/organizador/eventos";
        }
    }

    // RF07: exclui atividade própria (sem inscritos e evento não encerrado); AccessDeniedException propaga 403
    @PostMapping("/{atividadeId}/excluir")
    public String excluirAtividade(
            @PathVariable("eventoId") Long eventoId,
            @PathVariable("atividadeId") Long atividadeId,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            organizadorAtividadeService.excluirAtividade(eventoId, atividadeId, authentication.getName());
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Atividade excluída com sucesso.");
            return "redirect:/organizador/eventos/" + eventoId + "/atividades";
        } catch (RegraDeNegocioException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/organizador/eventos/" + eventoId + "/atividades";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/organizador/eventos";
        }
    }

    // Tela 9: lista inscritos da atividade própria e estado atual das presenças (RF08)
    @GetMapping("/{atividadeId}/inscritos")
    public String listarInscritos(
            @PathVariable("eventoId") Long eventoId,
            @PathVariable("atividadeId") Long atividadeId,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String email = authentication.getName();
            Atividade atividade = organizadorAtividadeService.buscarAtividadeDoEventoDoOrganizador(
                    eventoId, atividadeId, email);
            List<Inscricao> inscritos = organizadorAtividadeService.listarInscritosDaAtividade(
                    eventoId, atividadeId, email);
            long totalPresentes = inscritos.stream().filter(Inscricao::isPresente).count();

            model.addAttribute("evento", atividade.getEvento());
            model.addAttribute("atividade", atividade);
            model.addAttribute("inscritos", inscritos);
            model.addAttribute("totalPresentes", totalPresentes);
            return "organizador/inscritos";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/organizador/eventos";
        }
    }

    // RF08: registra presenças em lote (lista nula/vazia desmarca todos os inscritos da atividade)
    @PostMapping("/{atividadeId}/presenca")
    public String registrarPresencas(
            @PathVariable("eventoId") Long eventoId,
            @PathVariable("atividadeId") Long atividadeId,
            @RequestParam(name = "inscricoesPresentesIds", required = false) List<Long> inscricoesPresentesIds,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            organizadorAtividadeService.registrarPresencas(
                    eventoId, atividadeId, inscricoesPresentesIds, authentication.getName());
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Presenças atualizadas com sucesso!");
            return "redirect:/organizador/eventos/" + eventoId + "/atividades/" + atividadeId + "/inscritos";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/organizador/eventos";
        }
    }

    private void prepararModeloFormulario(
            Model model,
            Evento evento,
            AtividadeFormDTO atividadeForm,
            Long atividadeId,
            boolean modoEdicao
    ) {
        model.addAttribute("evento", evento);
        model.addAttribute("atividadeForm", atividadeForm);
        model.addAttribute("atividadeId", atividadeId);
        model.addAttribute("modoEdicao", modoEdicao);
        model.addAttribute("tiposAtividade", TipoAtividade.values());
    }
}
