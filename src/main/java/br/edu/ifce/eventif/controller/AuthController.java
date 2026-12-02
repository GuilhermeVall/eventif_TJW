package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.CadastroUsuarioDTO;
import br.edu.ifce.eventif.exception.EmailJaCadastradoException;
import br.edu.ifce.eventif.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Telas públicas de login e cadastro. O POST /login e o /logout são tratados pelo Spring Security (SecurityConfig).
@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (estaAutenticado(authentication)) {
            return "redirect:/";
        }
        return "auth/login";
    }

    @GetMapping("/cadastro")
    public String exibirCadastro(Authentication authentication, Model model) {
        if (estaAutenticado(authentication)) {
            return "redirect:/";
        }
        model.addAttribute("cadastro", new CadastroUsuarioDTO());
        return "auth/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("cadastro") CadastroUsuarioDTO cadastro,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes) {
        // RI02: erros de validação voltam ao formulário, exibidos por campo
        if (bindingResult.hasErrors()) {
            return "auth/cadastro";
        }

        try {
            usuarioService.cadastrarParticipante(cadastro);
        } catch (EmailJaCadastradoException e) {
            // RN01: erro vinculado ao campo e-mail
            bindingResult.rejectValue("email", "email.duplicado", e.getMessage());
            return "auth/cadastro";
        }

        // RI03: mensagem de sucesso exibida na tela de login após o redirect usando o padrão do layout base
        redirectAttributes.addFlashAttribute("mensagemSucesso", "Cadastro realizado com sucesso! Faça login para continuar.");
        return "redirect:/login";
    }

    // Anônimo (não logado) também chega aqui como Authentication, por isso é descartado explicitamente
    private boolean estaAutenticado(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
