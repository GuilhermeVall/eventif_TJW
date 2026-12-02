package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.service.CertificadoService;
import br.edu.ifce.eventif.service.InscricaoService;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

// Controller MVC fino responsável pelos fluxos de inscrição (RF11), cancelamento (RF12) e "Minhas inscrições" (RF13)
@Controller
@RequestMapping("/inscricoes")
public class InscricaoController {

    private final InscricaoService inscricaoService;
    private final CertificadoService certificadoService;

    // Injeção de dependências via construtor; delega todas as regras para a camada service (RT01)
    public InscricaoController(InscricaoService inscricaoService, CertificadoService certificadoService) {
        this.inscricaoService = inscricaoService;
        this.certificadoService = certificadoService;
    }

    // RF13 (Tela 4): lista apenas as inscrições do participante autenticado com presença e certificados disponíveis
    @GetMapping("/minhas")
    public String listarMinhasInscricoes(Principal principal, Model model) {
        // RS06: usuário obtido exclusivamente da sessão autenticada do Spring Security
        String emailParticipante = extrairEmailSessao(principal);

        model.addAttribute("inscricoes", inscricaoService.listarMinhasInscricoesResumo(emailParticipante));
        model.addAttribute("eventosCertificado", certificadoService.listarEventosComCertificadoDisponivel(emailParticipante));

        return "inscricoes/minhas";
    }

    // RF11: realiza a inscrição do participante autenticado na atividade (RN03, RN04, RN05 e RS06)
    @PostMapping("/atividades/{atividadeId}")
    public String inscrever(
            @PathVariable("atividadeId") Long atividadeId,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        // RS06: nunca recebe usuarioId do formulário; usa apenas Principal da sessão
        String emailParticipante = extrairEmailSessao(principal);

        try {
            Inscricao inscricao = inscricaoService.inscrever(atividadeId, emailParticipante);
            Long eventoId = inscricao.getAtividade().getEvento().getId();
            // RI03: feedback de sucesso via flash attribute
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Inscrição realizada com sucesso!");
            return "redirect:/eventos/" + eventoId;
        } catch (RegraDeNegocioException | RecursoNaoEncontradoException ex) {
            // RI03: feedback amigável de erro sem expor stacktrace
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/eventos";
        }
    }

    // RF12: cancela a própria inscrição antes do início da atividade (RN06 e RS06)
    // Obs.: AccessDeniedException não é capturada aqui para que tentativas em inscrições de terceiros retornem HTTP 403
    @PostMapping("/{id}/cancelar")
    public String cancelar(
            @PathVariable("id") Long inscricaoId,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        String emailParticipante = extrairEmailSessao(principal);

        try {
            inscricaoService.cancelar(inscricaoId, emailParticipante);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Inscrição cancelada com sucesso.");
        } catch (RegraDeNegocioException | RecursoNaoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
        }

        return "redirect:/inscricoes/minhas";
    }

    // Extrai o e-mail da sessão sem risco de NullPointerException (se nulo, o service lança AccessDeniedException)
    private String extrairEmailSessao(Principal principal) {
        return (principal != null) ? principal.getName() : null;
    }
}
