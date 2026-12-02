package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.service.CertificadoService;
import br.edu.ifce.eventif.service.dto.DadosCertificado;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

// Controller MVC fino responsável pela emissão/visualização da página imprimível de certificado (RF14 e RN07)
@Controller
@RequestMapping("/certificados")
public class CertificadoController {

    private final CertificadoService certificadoService;

    // Injeção de dependência via construtor (RT01)
    public CertificadoController(CertificadoService certificadoService) {
        this.certificadoService = certificadoService;
    }

    // RF14 (Tela 5): gera o certificado imprimível do participante autenticado para um evento ENCERRADO com presença
    @GetMapping("/eventos/{eventoId}")
    public String visualizarCertificado(
            @PathVariable("eventoId") Long eventoId,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        // RS06: identifica o participante exclusivamente pela sessão autenticada (null-safe)
        String emailParticipante = (principal != null) ? principal.getName() : null;

        try {
            DadosCertificado certificado = certificadoService.gerarCertificado(eventoId, emailParticipante);
            model.addAttribute("certificado", certificado);
            return "certificados/certificado";
        } catch (RegraDeNegocioException | RecursoNaoEncontradoException ex) {
            // RI03 + RN07: trata de forma amigável casos sem elegibilidade (evento não encerrado ou sem presença)
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/inscricoes/minhas";
        }
    }
}
