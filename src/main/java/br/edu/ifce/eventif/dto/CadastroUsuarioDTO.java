package br.edu.ifce.eventif.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Objects;

// Dados do formulário de cadastro público (RF01). Evita expor a entidade Usuario (e o hash da senha) na camada web.
public class CadastroUsuarioDTO {

    // Limites alinhados às colunas de Usuario (nome e e-mail com 150 caracteres)
    @NotBlank(message = "Informe seu nome completo.")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    private String nome;

    @NotBlank(message = "Informe seu e-mail.")
    @Email(message = "Informe um e-mail válido.")
    @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
    private String email;

    // Máximo de 72 por causa do limite do BCrypt (bytes acima disso seriam ignorados)
    @NotBlank(message = "Informe uma senha.")
    @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres.")
    private String senha;

    @NotBlank(message = "Confirme sua senha.")
    private String confirmacaoSenha;

    // Validação entre campos: a propriedade "confirmacaoValida" é exibida junto ao campo de confirmação no formulário
    @AssertTrue(message = "A confirmação de senha não confere com a senha.")
    public boolean isConfirmacaoValida() {
        return Objects.equals(senha, confirmacaoSenha);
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

    public String getConfirmacaoSenha() {
        return confirmacaoSenha;
    }

    public void setConfirmacaoSenha(String confirmacaoSenha) {
        this.confirmacaoSenha = confirmacaoSenha;
    }
}
