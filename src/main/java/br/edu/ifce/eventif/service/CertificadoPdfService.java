package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.service.dto.DadosCertificado;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

// Serviço responsável por gerar o arquivo PDF real do certificado no servidor via OpenPDF (EX03)
@Service
public class CertificadoPdfService {

    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Color VERDE_IFCE = new Color(25, 135, 84);
    private static final Color CINZA_ESCURO = new Color(33, 37, 41);
    private static final Color CINZA_MUTED = new Color(108, 117, 125);
    private static final Color FUNDO_CABECALHO = new Color(236, 245, 240);

    // Gera os bytes de um PDF em formato A4 paisagem a partir dos dados já validados pela regra RN07
    public byte[] gerarPdf(DadosCertificado dados) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 56, 56, 48, 48);

        try {
            PdfWriter writer = PdfWriter.getInstance(document, outputStream);
            document.open();

            desenharBordaDupla(writer, document.getPageSize());

            Font fonteInstituicao = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, CINZA_MUTED);
            Font fonteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, VERDE_IFCE);
            Font fonteCorpo = FontFactory.getFont(FontFactory.HELVETICA, 13, CINZA_ESCURO);
            Font fonteCorpoNegrito = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, CINZA_ESCURO);
            Font fonteNome = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, CINZA_ESCURO);
            Font fonteSecao = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, CINZA_MUTED);
            Font fonteTabelaCabecalho = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, CINZA_ESCURO);
            Font fonteTabelaTexto = FontFactory.getFont(FontFactory.HELVETICA, 10, CINZA_ESCURO);
            Font fonteRodape = FontFactory.getFont(FontFactory.HELVETICA, 9, CINZA_MUTED);
            Font fonteCodigo = FontFactory.getFont(FontFactory.COURIER_BOLD, 11, CINZA_ESCURO);

            // Cabeçalho institucional
            Paragraph instituicao = new Paragraph(
                    "INSTITUTO FEDERAL DE EDUCAÇÃO, CIÊNCIA E TECNOLOGIA DO CEARÁ — EVENTIF",
                    fonteInstituicao
            );
            instituicao.setAlignment(Element.ALIGN_CENTER);
            document.add(instituicao);

            Paragraph titulo = new Paragraph("CERTIFICADO DE PARTICIPAÇÃO", fonteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingBefore(6);
            titulo.setSpacingAfter(18);
            document.add(titulo);

            // Texto principal com nome do participante, evento e carga horária total
            Paragraph intro = new Paragraph("Certificamos que", fonteCorpo);
            intro.setAlignment(Element.ALIGN_CENTER);
            document.add(intro);

            Paragraph nomeParticipante = new Paragraph(dados.participante().getNome(), fonteNome);
            nomeParticipante.setAlignment(Element.ALIGN_CENTER);
            nomeParticipante.setSpacingBefore(6);
            nomeParticipante.setSpacingAfter(12);
            document.add(nomeParticipante);

            Paragraph corpo = new Paragraph();
            corpo.setAlignment(Element.ALIGN_CENTER);
            corpo.setLeading(20);
            corpo.setSpacingAfter(18);
            corpo.add(new Chunk("participou do evento ", fonteCorpo));
            corpo.add(new Chunk(dados.evento().getTitulo(), fonteCorpoNegrito));
            corpo.add(new Chunk(" (" + dados.evento().getCategoria().getNome() + "), realizado em ", fonteCorpo));
            corpo.add(new Chunk(dados.evento().getLocal(), fonteCorpoNegrito));
            corpo.add(new Chunk(", no período de ", fonteCorpo));
            corpo.add(new Chunk(dados.evento().getDataInicio().format(DATA_FMT), fonteCorpoNegrito));
            corpo.add(new Chunk(" a ", fonteCorpo));
            corpo.add(new Chunk(dados.evento().getDataFim().format(DATA_FMT), fonteCorpoNegrito));
            corpo.add(new Chunk(", totalizando a carga horária de ", fonteCorpo));
            corpo.add(new Chunk(dados.cargaHorariaTotal() + " hora(s)", fonteCorpoNegrito));
            corpo.add(new Chunk(".", fonteCorpo));
            document.add(corpo);

            // Tabela com as atividades que tiveram presença confirmada (RN07)
            Paragraph tituloAtividades = new Paragraph("ATIVIDADES COM PRESENÇA CONFIRMADA", fonteSecao);
            tituloAtividades.setSpacingAfter(6);
            document.add(tituloAtividades);

            PdfPTable tabela = new PdfPTable(new float[]{4.2f, 1.5f, 3.0f, 1.3f});
            tabela.setWidthPercentage(100);
            tabela.setSpacingAfter(18);

            adicionarCelulaCabecalho(tabela, "Atividade", fonteTabelaCabecalho, Element.ALIGN_LEFT);
            adicionarCelulaCabecalho(tabela, "Tipo", fonteTabelaCabecalho, Element.ALIGN_CENTER);
            adicionarCelulaCabecalho(tabela, "Ministrante", fonteTabelaCabecalho, Element.ALIGN_LEFT);
            adicionarCelulaCabecalho(tabela, "Carga horária", fonteTabelaCabecalho, Element.ALIGN_CENTER);

            for (Atividade atividade : dados.atividadesComPresenca()) {
                adicionarCelulaCorpo(tabela, atividade.getTitulo(), fonteTabelaTexto, Element.ALIGN_LEFT);
                adicionarCelulaCorpo(tabela, atividade.getTipo().name(), fonteTabelaTexto, Element.ALIGN_CENTER);
                adicionarCelulaCorpo(tabela, atividade.getMinistrante(), fonteTabelaTexto, Element.ALIGN_LEFT);
                adicionarCelulaCorpo(tabela, atividade.getCargaHoraria() + "h", fonteTabelaTexto, Element.ALIGN_CENTER);
            }

            PdfPCell celulaTotalLabel = new PdfPCell(new Phrase("Carga horária total", fonteTabelaCabecalho));
            celulaTotalLabel.setColspan(3);
            celulaTotalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            celulaTotalLabel.setPadding(6);
            celulaTotalLabel.setBackgroundColor(FUNDO_CABECALHO);
            tabela.addCell(celulaTotalLabel);

            PdfPCell celulaTotalValor = new PdfPCell(new Phrase(dados.cargaHorariaTotal() + "h", fonteTabelaCabecalho));
            celulaTotalValor.setHorizontalAlignment(Element.ALIGN_CENTER);
            celulaTotalValor.setPadding(6);
            celulaTotalValor.setBackgroundColor(FUNDO_CABECALHO);
            tabela.addCell(celulaTotalValor);

            document.add(tabela);

            // Rodapé com organizador, data de emissão e código de validação
            PdfPTable rodape = new PdfPTable(2);
            rodape.setWidthPercentage(100);

            Paragraph esq = new Paragraph();
            esq.add(new Chunk("Organização: ", fonteTabelaCabecalho));
            esq.add(new Chunk(dados.evento().getOrganizador().getNome() + "\n", fonteRodape));
            esq.add(new Chunk("Emitido em: ", fonteTabelaCabecalho));
            esq.add(new Chunk(dados.dataEmissao().format(DATA_HORA_FMT), fonteRodape));

            PdfPCell celulaEsq = new PdfPCell(esq);
            celulaEsq.setBorder(Rectangle.NO_BORDER);
            rodape.addCell(celulaEsq);

            Paragraph dir = new Paragraph();
            dir.setAlignment(Element.ALIGN_RIGHT);
            dir.add(new Chunk("Código de validação:\n", fonteRodape));
            dir.add(new Chunk(dados.codigoValidacao(), fonteCodigo));

            PdfPCell celulaDir = new PdfPCell(dir);
            celulaDir.setBorder(Rectangle.NO_BORDER);
            celulaDir.setHorizontalAlignment(Element.ALIGN_RIGHT);
            rodape.addCell(celulaDir);

            document.add(rodape);
            document.close();
            return outputStream.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("Erro ao gerar o PDF do certificado.", ex);
        }
    }

    // Desenha moldura dupla institucional na folha A4 paisagem
    private void desenharBordaDupla(PdfWriter writer, Rectangle pageSize) {
        PdfContentByte canvas = writer.getDirectContent();
        canvas.setColorStroke(VERDE_IFCE);

        canvas.setLineWidth(2.5f);
        canvas.rectangle(24, 24, pageSize.getWidth() - 48, pageSize.getHeight() - 48);
        canvas.stroke();

        canvas.setLineWidth(1.0f);
        canvas.rectangle(30, 30, pageSize.getWidth() - 60, pageSize.getHeight() - 60);
        canvas.stroke();
    }

    private void adicionarCelulaCabecalho(PdfPTable tabela, String texto, Font fonte, int alinhamento) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, fonte));
        cell.setHorizontalAlignment(alinhamento);
        cell.setPadding(6);
        cell.setBackgroundColor(FUNDO_CABECALHO);
        tabela.addCell(cell);
    }

    private void adicionarCelulaCorpo(PdfPTable tabela, String texto, Font fonte, int alinhamento) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, fonte));
        cell.setHorizontalAlignment(alinhamento);
        cell.setPadding(6);
        tabela.addCell(cell);
    }
}
