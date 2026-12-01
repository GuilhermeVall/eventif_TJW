package br.edu.ifce.eventif.service.dto;

import br.edu.ifce.eventif.model.Atividade;

// Record Java 21 imutável com métricas de inscrição e vagas restantes para o painel do organizador (RF07 / RF08)
public record OrganizadorAtividadeResumo(
        Atividade atividade,
        long totalInscritos,
        long vagasRestantes
) {
}
