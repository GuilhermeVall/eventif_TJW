package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.CategoriaFormDTO;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.service.AdminCategoriaService;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Controller MVC fino para o CRUD de Categorias restrito a ROLE_ADMIN (RF03 / RS04 / RT01)
@Controller
@RequestMapping("/admin/categorias")
public class AdminCategoriaController {

    private final AdminCategoriaService adminCategoriaService;

    public AdminCategoriaController(AdminCategoriaService adminCategoriaService) {
        this.adminCategoriaService = adminCategoriaService;
    }

    @GetMapping
    public String listarCategorias(Model model) {
        model.addAttribute("categorias", adminCategoriaService.listarTodas());
        return "admin/categorias";
    }

    @GetMapping("/nova")
    public String exibirFormularioCriacao(Model model) {
        prepararModeloFormulario(model, new CategoriaFormDTO(), null, false);
        return "admin/categoria-form";
    }

    @PostMapping
    public String criarCategoria(
            @Valid @ModelAttribute("categoriaForm") CategoriaFormDTO categoriaForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepararModeloFormulario(model, categoriaForm, null, false);
            return "admin/categoria-form";
        }

        try {
            Categoria categoria = adminCategoriaService.criar(categoriaForm);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Categoria '" + categoria.getNome() + "' criada com sucesso.");
            return "redirect:/admin/categorias";
        } catch (RegraDeNegocioException ex) {
            bindingResult.rejectValue("nome", "categoria.duplicada", ex.getMessage());
            prepararModeloFormulario(model, categoriaForm, null, false);
            return "admin/categoria-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String exibirFormularioEdicao(
            @PathVariable("id") Long id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            CategoriaFormDTO form = adminCategoriaService.prepararFormularioEdicao(id);
            prepararModeloFormulario(model, form, id, true);
            return "admin/categoria-form";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/admin/categorias";
        }
    }

    @PostMapping("/{id}/editar")
    public String atualizarCategoria(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("categoriaForm") CategoriaFormDTO categoriaForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepararModeloFormulario(model, categoriaForm, id, true);
            return "admin/categoria-form";
        }

        try {
            adminCategoriaService.atualizar(id, categoriaForm);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Categoria atualizada com sucesso.");
            return "redirect:/admin/categorias";
        } catch (RegraDeNegocioException ex) {
            bindingResult.rejectValue("nome", "categoria.duplicada", ex.getMessage());
            prepararModeloFormulario(model, categoriaForm, id, true);
            return "admin/categoria-form";
        } catch (RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/admin/categorias";
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluirCategoria(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            adminCategoriaService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Categoria excluída com sucesso.");
        } catch (RegraDeNegocioException | RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
        }
        return "redirect:/admin/categorias";
    }

    private void prepararModeloFormulario(Model model, CategoriaFormDTO form, Long categoriaId, boolean modoEdicao) {
        model.addAttribute("categoriaForm", form);
        model.addAttribute("categoriaId", categoriaId);
        model.addAttribute("modoEdicao", modoEdicao);
    }
}
