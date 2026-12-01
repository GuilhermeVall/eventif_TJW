package br.edu.ifce.eventif.service.dto;

import br.edu.ifce.eventif.model.Inscricao;

// Record Java 21 imutável com os dados prontos de cada inscrição para a tela "Minhas inscrições" (RF13)
public record MinhaInscricaoResumo(
        Inscricao inscricao,
        boolean podeCancelar,
        boolean certificadoDisponivel
) {
}
