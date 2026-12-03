package br.edu.ifce.eventif;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import br.edu.ifce.eventif.model.enums.TipoAtividade;
import br.edu.ifce.eventif.service.CertificadoPdfService;
import br.edu.ifce.eventif.service.dto.DadosCertificado;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Teste unitário do gerador de certificado em PDF (EX03)
class CertificadoPdfServiceTest {

    private final CertificadoPdfService pdfService = new CertificadoPdfService();

    @Test
    @DisplayName("EX03: Deve gerar um arquivo PDF válido a partir dos dados do certificado")
    void deveGerarPdfValidoDoCertificado() {
        Usuario participante = new Usuario("Participante Teste", "participante@eventif.edu.br", "$2a$10$hash", true);
        participante.setId(1L);

        Usuario organizador = new Usuario("Organizador Teste", "organizador@eventif.edu.br", "$2a$10$hash", true);
        organizador.setId(2L);

        Categoria categoria = new Categoria("Tecnologia");
        categoria.setId(1L);

        Evento evento = new Evento();
        evento.setId(10L);
        evento.setTitulo("Congresso de Engenharia de Software");
        evento.setDescricao("Descrição do congresso");
        evento.setLocal("IFCE Campus Fortaleza");
        evento.setDataInicio(LocalDate.of(2026, 10, 1));
        evento.setDataFim(LocalDate.of(2026, 10, 3));
        evento.setStatus(StatusEvento.ENCERRADO);
        evento.setCategoria(categoria);
        evento.setOrganizador(organizador);

        Atividade atividade = new Atividade();
        atividade.setId(100L);
        atividade.setTitulo("Minicurso de Spring Boot");
        atividade.setTipo(TipoAtividade.MINICURSO);
        atividade.setMinistrante("Prof. Esp. Corneli Gomes Furtado Júnior");
        atividade.setInicio(LocalDateTime.of(2026, 10, 1, 14, 0));
        atividade.setFim(LocalDateTime.of(2026, 10, 1, 18, 0));
        atividade.setCargaHoraria(4);
        atividade.setVagas(30);
        atividade.setEvento(evento);

        DadosCertificado dados = new DadosCertificado(
                participante,
                evento,
                List.of(atividade),
                4,
                "EVENTIF-E10-U1-4H",
                LocalDateTime.of(2026, 12, 2, 23, 0)
        );

        byte[] pdf = pdfService.gerarPdf(dados);

        assertTrue(pdf.length > 500, "O PDF gerado deve conter conteúdo substancial");
        String cabecalho = new String(pdf, 0, 5, StandardCharsets.US_ASCII);
        assertTrue(cabecalho.equals("%PDF-"), "O arquivo gerado deve começar com a assinatura padrão %PDF-");
    }
}
