package br.edu.ifce.eventif.model.enums;

// Estados possíveis do ciclo de vida de um evento (persistidos como texto no banco via EnumType.STRING)
public enum StatusEvento {
    RASCUNHO,   // Em preparação pelo organizador; ainda não visível no catálogo público
    PUBLICADO,  // Visível no catálogo público e aberto para inscrições nas atividades
    ENCERRADO   // Finalizado; libera emissão de certificados para participantes com presença confirmada
}
