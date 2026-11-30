package br.edu.ifce.eventif.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

// Marca a classe como entidade JPA mapeada para a tabela "perfis" no PostgreSQL
@Entity
@Table(name = "perfis")
public class Perfil {

    // Chave primária gerada automaticamente pelo banco (coluna IDENTITY / serial)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome único do papel de acesso (ex.: ROLE_PARTICIPANTE, ROLE_ORGANIZADOR, ROLE_ADMIN); não pode ser vazio
    @NotBlank
    @Column(nullable = false, unique = true, length = 50)
    private String nome;

    // Lado inverso do relacionamento N:N com Usuario (a tabela de junção é controlada pelo atributo "perfis" em Usuario)
    @ManyToMany(mappedBy = "perfis")
    private Set<Usuario> usuarios = new HashSet<>();

    public Perfil() {
    }

    public Perfil(String nome) {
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

    public Set<Usuario> getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(Set<Usuario> usuarios) {
        this.usuarios = usuarios;
    }

    // Compara entidades apenas pelo id (quando persistido), evitando carregar coleções LAZY acidentalmente
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Perfil perfil)) return false;
        return id != null && Objects.equals(id, perfil.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
