package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.service.AdminUsuarioService;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Controller MVC fino para listagem de usuários e concessão/revogação de ROLE_ORGANIZADOR (RF04 / RS04 / RT01)
@Controller
@RequestMapping("/admin/usuarios")
public class AdminUsuarioController {

    private final AdminUsuarioService adminUsuarioService;

    public AdminUsuarioController(AdminUsuarioService adminUsuarioService) {
        this.adminUsuarioService = adminUsuarioService;
    }

    // RF04 (Tela 10): lista todos os usuários com seus perfis atuais
    @GetMapping
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", adminUsuarioService.listarUsuariosResumo());
        return "admin/usuarios";
    }

    // RF04: concede o papel ROLE_ORGANIZADOR ao usuário selecionado e informa o resultado via flash attribute (RI03)
    @PostMapping("/{id}/conceder-organizador")
    public String concederOrganizador(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = adminUsuarioService.concederOrganizador(id);
            redirectAttributes.addFlashAttribute(
                    "mensagemSucesso",
                    "Perfil de organizador concedido a " + usuario.getNome() + "."
            );
        } catch (RegraDeNegocioException | RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    // RF04: remove o papel ROLE_ORGANIZADOR mantendo a conta com pelo menos ROLE_PARTICIPANTE
    @PostMapping("/{id}/revogar-organizador")
    public String revogarOrganizador(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = adminUsuarioService.revogarOrganizador(id);
            redirectAttributes.addFlashAttribute(
                    "mensagemSucesso",
                    "Perfil de organizador removido de " + usuario.getNome() + "."
            );
        } catch (RegraDeNegocioException | RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}
