package br.edu.ifce.eventif.service.dto;

import br.edu.ifce.eventif.model.Evento;

import java.util.List;

// Record Java 21 imutável que agrupa o evento publicado e o resumo de suas atividades com vagas restantes (RF10)
public record EventoDetalhes(
        Evento evento,
        List<AtividadeResumo> atividades
) {
}
