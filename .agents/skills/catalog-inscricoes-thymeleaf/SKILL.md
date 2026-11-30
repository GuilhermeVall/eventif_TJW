---
name: catalog-inscricoes-thymeleaf
description: Implementa páginas Thymeleaf, controllers e services do catálogo público, detalhes do evento, inscrições, cancelamento, minhas inscrições e certificado imprimível do EventIF. Use ao trabalhar nessas telas e fluxos.
---

# Skill: Catálogo, Inscrições e Certificado — EventIF

## Objetivo
Implementar os fluxos de visualização de eventos/atividades, inscrição/cancelamento de participantes e certificado imprimível com código/validação simples.

## Instruções
1. Manter controllers finos delegando regras para a camada `service`.
2. Respeitar paginação e filtro por categoria no catálogo público de eventos publicados.
3. Calcular vagas restantes com base na capacidade da atividade e inscrições ativas/existentes.
4. Validar regras de inscrição e cancelamento no `service` (ex.: duplicidade, falta de vagas, prazo antes do início, presença/elegibilidade para certificado).
5. Criar views Thymeleaf limpas e reutilizáveis, incluindo versão imprimível (`@media print`) para certificado quando aplicável.

## O que evitar
- Não acessar `HttpServletRequest` ou banco diretamente dentro de templates Thymeleaf para lógica pesada.
- Não ignorar tratamento de erros amigável ao usuário nas telas.