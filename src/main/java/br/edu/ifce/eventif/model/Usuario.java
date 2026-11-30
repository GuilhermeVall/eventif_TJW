package br.edu.ifce.eventif.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

// Entidade JPA mapeada para a tabela "usuarios"
@Entity
@Table(name = "usuarios")
public class Usuario {

    // Chave primária gerada automaticamente pelo banco (IDENTITY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome completo obrigatório (rejeita nulo, vazio ou apenas espaços via Bean Validation)
    @NotBlank
    @Column(nullable = false, length = 150)
    private String nome;

    // E-mail obrigatório, validado em formato de e-mail e único no banco (usado como login)
    @NotBlank
    @Email
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // Armazena o hash BCrypt da senha (a criptografia é feita na camada de serviço/segurança, nunca na entidade)
    @NotBlank
    @Column(nullable = false)
    private String senha;

    // Indica se a conta do usuário está ativa para autenticação (valor padrão true)
    @Column(nullable = false)
    private boolean ativo = true;

    // Relacionamento N:N com Perfil em carregamento preguiçoso (LAZY) via tabela intermediária "usuario_perfis"
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "usuario_perfis",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "perfil_id")
    )
    private Set<Perfil> perfis = new HashSet<>();

    public Usuario() {
    }

    public Usuario(String nome, String email, String senha, boolean ativo) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.ativo = ativo;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public Set<Perfil> getPerfis() {
        return perfis;
    }

    public void setPerfis(Set<Perfil> perfis) {
        this.perfis = perfis;
    }

    // Compara entidades apenas pelo id (quando persistido), mantendo segurança com coleções LAZY
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario usuario)) return false;
        return id != null && Objects.equals(id, usuario.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
