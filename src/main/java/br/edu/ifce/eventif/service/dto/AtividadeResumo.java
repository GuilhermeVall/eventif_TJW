package br.edu.ifce.eventif.service.dto;

import br.edu.ifce.eventif.model.Atividade;

// Record Java 21 imutável com os dados prontos de cada atividade para a tela de detalhes do evento (RF10)
public record AtividadeResumo(
        Atividade atividade,
        long vagasRestantes,
        boolean usuarioInscrito,
        Long inscricaoId,
        boolean podeCancelar
) {
}
