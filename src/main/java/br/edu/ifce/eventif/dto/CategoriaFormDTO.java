package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO de formulário para criação e edição de Categoria pelo administrador (RF03 / RT03)
public class CategoriaFormDTO {

    @NotBlank(message = "Informe o nome da categoria.")
    @Size(max = 100, message = "O nome da categoria deve ter no máximo 100 caracteres.")
    private String nome;

    public CategoriaFormDTO() {
    }

    public static CategoriaFormDTO fromEntity(Categoria categoria) {
        CategoriaFormDTO dto = new CategoriaFormDTO();
        dto.setNome(categoria.getNome());
        return dto;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
