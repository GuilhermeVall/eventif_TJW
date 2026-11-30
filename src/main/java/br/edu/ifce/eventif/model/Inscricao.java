package br.edu.ifce.eventif.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Objects;

// Entidade JPA mapeada para a tabela "inscricoes"
// @UniqueConstraint garante no banco que o mesmo usuário não possa se inscrever duas vezes na mesma atividade
@Entity
@Table(
        name = "inscricoes",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_inscricao_usuario_atividade",
                columnNames = {"usuario_id", "atividade_id"}
        )
)
public class Inscricao {

    // Chave primária gerada automaticamente pelo banco (IDENTITY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Data e hora em que a inscrição foi realizada (preenchida automaticamente com o instante atual)
    @NotNull
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    // Indica se o organizador confirmou presença do participante (requisito para emissão do certificado)
    @Column(nullable = false)
    private boolean presente = false;

    // Relacionamento N:1 obrigatório com o participante inscrito (LAZY; FK em usuario_id)
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Relacionamento N:1 obrigatório com a atividade escolhida (LAZY; FK em atividade_id)
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "atividade_id", nullable = false)
    private Atividade atividade;

    public Inscricao() {
    }

    public Inscricao(Usuario usuario, Atividade atividade) {
        this.usuario = usuario;
        this.atividade = atividade;
        this.dataHora = LocalDateTime.now();
        this.presente = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public boolean isPresente() {
        return presente;
    }

    public void setPresente(boolean presente) {
        this.presente = presente;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Atividade getAtividade() {
        return atividade;
    }

    public void setAtividade(Atividade atividade) {
        this.atividade = atividade;
    }

    // Compara entidades apenas pelo id (quando persistido), evitando disparar queries LAZY
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Inscricao inscricao)) return false;
        return id != null && Objects.equals(id, inscricao.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
