package br.edu.ifce.eventif.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Entidade JPA mapeada para a tabela "categorias" (usada para classificar e filtrar eventos)
@Entity
@Table(name = "categorias")
public class Categoria {

    // Chave primária gerada automaticamente pelo banco (IDENTITY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome único e obrigatório da categoria (ex.: Tecnologia, Cultura, Extensão)
    @NotBlank
    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    // Lado inverso 1:N com Evento (carregamento LAZY por padrão; chave estrangeira fica em Evento.categoria)
    @OneToMany(mappedBy = "categoria")
    private List<Evento> eventos = new ArrayList<>();

    public Categoria() {
    }

    public Categoria(String nome) {
        this.nome = nome;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<Evento> getEventos() {
        return eventos;
    }

    public void setEventos(List<Evento> eventos) {
        this.eventos = eventos;
    }

    // Compara entidades apenas pelo id (quando persistido), evitando disparar carregamento de "eventos"
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Categoria categoria)) return false;
        return id != null && Objects.equals(id, categoria.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
