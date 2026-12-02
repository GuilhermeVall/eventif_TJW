package br.edu.ifce.eventif.service.dto;

import br.edu.ifce.eventif.model.Usuario;

import java.util.List;

// Record Java 21 imutável com os perfis e indicador de organizador prontos para a tela administrativa (RF04)
public record AdminUsuarioResumo(
        Usuario usuario,
        boolean organizador,
        List<String> nomesPerfis
) {
}
