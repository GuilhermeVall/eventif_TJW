package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.service.CertificadoPdfService;
import br.edu.ifce.eventif.service.CertificadoService;
import br.edu.ifce.eventif.service.dto.DadosCertificado;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

// Controller MVC fino responsável pela página imprimível (RF14) e download em PDF (EX03) do certificado
@Controller
@RequestMapping("/certificados")
public class CertificadoController {

    private final CertificadoService certificadoService;
    private final CertificadoPdfService certificadoPdfService;

    // Injeção de dependências via construtor (RT01)
    public CertificadoController(
            CertificadoService certificadoService,
            CertificadoPdfService certificadoPdfService
    ) {
        this.certificadoService = certificadoService;
        this.certificadoPdfService = certificadoPdfService;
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

    // EX03: gera e envia para download o certificado em PDF real (application/pdf), aplicando RN07 e RS06 no servidor
    @GetMapping("/eventos/{eventoId}/pdf")
    public Object baixarCertificadoPdf(
            @PathVariable("eventoId") Long eventoId,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        String emailParticipante = (principal != null) ? principal.getName() : null;

        try {
            DadosCertificado certificado = certificadoService.gerarCertificado(eventoId, emailParticipante);
            byte[] pdfBytes = certificadoPdfService.gerarPdf(certificado);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(
                    ContentDisposition.attachment()
                            .filename("certificado-eventif-evento-" + eventoId + ".pdf")
                            .build()
            );

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (RegraDeNegocioException | RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/inscricoes/minhas";
        }
    }
}
