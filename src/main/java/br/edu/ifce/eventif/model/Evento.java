package br.edu.ifce.eventif.model;

import br.edu.ifce.eventif.model.enums.StatusEvento;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Entidade JPA mapeada para a tabela "eventos"
@Entity
@Table(name = "eventos")
public class Evento {

    // Chave primária gerada automaticamente pelo banco (IDENTITY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Título obrigatório do evento
    @NotBlank
    @Column(nullable = false, length = 200)
    private String titulo;

    // Descrição detalhada mapeada como TEXT no PostgreSQL para permitir textos longos
    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    // Local físico ou virtual onde o evento ocorrerá
    @NotBlank
    @Column(nullable = false, length = 200)
    private String local;

    // Data de início do evento usando java.time.LocalDate (apenas data, sem horário)
    @NotNull
    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    // Data de encerramento do evento
    @NotNull
    @Column(name = "data_fim", nullable = false)
    private LocalDate dataFim;

    // Status salvo como texto (EnumType.STRING) para evitar corrupção de dados se o enum mudar de ordem; inicia como RASCUNHO
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusEvento status = StatusEvento.RASCUNHO;

    // Relacionamento N:1 obrigatório com Categoria (LAZY evita consultas desnecessárias; FK em categoria_id)
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // Relacionamento N:1 obrigatório com Usuario responsável pelo evento (usado para validar propriedade / erro 403)
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizador_id", nullable = false)
    private Usuario organizador;

    // Relacionamento 1:N com Atividade; CascadeType.ALL e orphanRemoval propagam persistência/remoção das atividades filhas
    @OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Atividade> atividades = new ArrayList<>();

    public Evento() {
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

    public StatusEvento getStatus() {
        return status;
    }

    public void setStatus(StatusEvento status) {
        this.status = status;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Usuario getOrganizador() {
        return organizador;
    }

    public void setOrganizador(Usuario organizador) {
        this.organizador = organizador;
    }

    public List<Atividade> getAtividades() {
        return atividades;
    }

    public void setAtividades(List<Atividade> atividades) {
        this.atividades = atividades;
    }

    // Compara entidades apenas pelo id (quando persistido), evitando carregar coleções LAZY
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Evento evento)) return false;
        return id != null && Objects.equals(id, evento.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
