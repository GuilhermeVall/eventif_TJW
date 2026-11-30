package br.edu.ifce.eventif.model;

import br.edu.ifce.eventif.model.enums.TipoAtividade;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Entidade JPA mapeada para a tabela "atividades" (palestras, minicursos e oficinas de um evento)
@Entity
@Table(name = "atividades")
public class Atividade {

    // Chave primária gerada automaticamente pelo banco (IDENTITY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Título obrigatório da atividade
    @NotBlank
    @Column(nullable = false, length = 200)
    private String titulo;

    // Tipo da atividade persistido como texto (PALESTRA, MINICURSO, OFICINA) via EnumType.STRING
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoAtividade tipo;

    // Nome do palestrante ou instrutor responsável pela atividade
    @NotBlank
    @Column(nullable = false, length = 150)
    private String ministrante;

    // Data e hora de início da atividade (java.time.LocalDateTime; usada também para validar prazo de cancelamento)
    @NotNull
    @Column(nullable = false)
    private LocalDateTime inicio;

    // Data e hora de término da atividade
    @NotNull
    @Column(nullable = false)
    private LocalDateTime fim;

    // Carga horária em horas (deve ser maior que zero via @Positive; usada no cálculo do certificado)
    @NotNull
    @Positive
    @Column(name = "carga_horaria", nullable = false)
    private Integer cargaHoraria;

    // Capacidade máxima de participantes (deve ser maior que zero via @Positive; base para cálculo de vagas restantes)
    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer vagas;

    // Relacionamento N:1 obrigatório com Evento (carregamento LAZY; FK em evento_id)
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    // Relacionamento 1:N com Inscricao; remove inscrições órfãs caso a atividade seja excluída
    @OneToMany(mappedBy = "atividade", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Inscricao> inscricoes = new ArrayList<>();

    public Atividade() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Evento getEvento() {
        return evento;
    }

    public void setEvento(Evento evento) {
        this.evento = evento;
    }

    public List<Inscricao> getInscricoes() {
        return inscricoes;
    }

    public void setInscricoes(List<Inscricao> inscricoes) {
        this.inscricoes = inscricoes;
    }

    // Compara entidades apenas pelo id (quando persistido), evitando carregar coleções LAZY
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Atividade atividade)) return false;
        return id != null && Objects.equals(id, atividade.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
