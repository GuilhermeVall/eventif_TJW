package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Evento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// DTO de formulário para criação e edição de Evento pelo organizador (RF05 / RT03)
public class EventoFormDTO {

    @NotBlank(message = "Informe o título do evento.")
    @Size(max = 200, message = "O título deve ter no máximo 200 caracteres.")
    private String titulo;

    @NotBlank(message = "Informe a descrição do evento.")
    private String descricao;

    @NotBlank(message = "Informe o local do evento.")
    @Size(max = 200, message = "O local deve ter no máximo 200 caracteres.")
    private String local;

    @NotNull(message = "Informe a data de início do evento.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataInicio;

    @NotNull(message = "Informe a data de término do evento.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataFim;

    @NotNull(message = "Selecione uma categoria.")
    private Long categoriaId;

    public EventoFormDTO() {
    }

    // Converte uma entidade Evento existente para preencher o formulário de edição
    public static EventoFormDTO fromEntity(Evento evento) {
        EventoFormDTO dto = new EventoFormDTO();
        dto.setTitulo(evento.getTitulo());
        dto.setDescricao(evento.getDescricao());
        dto.setLocal(evento.getLocal());
        dto.setDataInicio(evento.getDataInicio());
        dto.setDataFim(evento.getDataFim());
        if (evento.getCategoria() != null) {
            dto.setCategoriaId(evento.getCategoria().getId());
        }
        return dto;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }
}
