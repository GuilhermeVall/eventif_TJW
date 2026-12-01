package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.enums.TipoAtividade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

// DTO de formulário para criação e edição de Atividade pelo organizador (RF07 / RT03)
public class AtividadeFormDTO {

    @NotBlank(message = "Informe o título da atividade.")
    @Size(max = 200, message = "O título deve ter no máximo 200 caracteres.")
    private String titulo;

    @NotNull(message = "Selecione o tipo da atividade.")
    private TipoAtividade tipo;

    @NotBlank(message = "Informe o nome do ministrante.")
    @Size(max = 150, message = "O nome do ministrante deve ter no máximo 150 caracteres.")
    private String ministrante;

    // Formato compatível com inputs HTML5 <input type="datetime-local">
    @NotNull(message = "Informe a data e hora de início da atividade.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime inicio;

    @NotNull(message = "Informe a data e hora de término da atividade.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fim;

    @NotNull(message = "Informe a carga horária da atividade.")
    @Positive(message = "A carga horária deve ser maior que zero.")
    private Integer cargaHoraria;

    @NotNull(message = "Informe a quantidade de vagas.")
    @Positive(message = "A quantidade de vagas deve ser maior que zero.")
    private Integer vagas;

    public AtividadeFormDTO() {
    }

    // Converte uma entidade Atividade existente para preencher o formulário de edição
    public static AtividadeFormDTO fromEntity(Atividade atividade) {
        AtividadeFormDTO dto = new AtividadeFormDTO();
        dto.setTitulo(atividade.getTitulo());
        dto.setTipo(atividade.getTipo());
        dto.setMinistrante(atividade.getMinistrante());
        dto.setInicio(atividade.getInicio());
        dto.setFim(atividade.getFim());
        dto.setCargaHoraria(atividade.getCargaHoraria());
        dto.setVagas(atividade.getVagas());
        return dto;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public TipoAtividade getTipo() {
        return tipo;
    }

    public void setTipo(TipoAtividade tipo) {
        this.tipo = tipo;
    }

    public String getMinistrante() {
        return ministrante;
    }

    public void setMinistrante(String ministrante) {
        this.ministrante = ministrante;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public void setFim(LocalDateTime fim) {
        this.fim = fim;
    }

    public Integer getCargaHoraria() {
        return cargaHoraria;
    }

    public void setCargaHoraria(Integer cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }

    public Integer getVagas() {
        return vagas;
    }

    public void setVagas(Integer vagas) {
        this.vagas = vagas;
    }
}
