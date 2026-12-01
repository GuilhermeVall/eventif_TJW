---
name: organizer-flow-eventif
description: Implementa controllers, services, DTOs e páginas Thymeleaf do módulo do Organizador do EventIF (CRUD de eventos próprios, publicação/encerramento, CRUD de atividades, lista de inscritos e marcação de presença com validação de ownership HTTP 403). Use ao trabalhar nas rotas /organizador/** e fluxos do organizador.
---

# Skill: Módulo do Organizador — EventIF

## Objetivo
Implementar os fluxos do Organizador no EventIF cobrindo CRUD de eventos próprios (RF05), publicação e encerramento de eventos (RF06), CRUD de atividades vinculadas a eventos próprios (RF07) e listagem de inscritos com confirmação de presença (RF08), garantindo validação de regras de negócio no `service` e controle de propriedade no servidor (HTTP 403).

## Instruções

### Arquitetura e Regras de Negócio (RT01, RN02, RF05–RF08)
1. Manter controllers finos em `br.edu.ifce.eventif.controller`, delegando toda regra de negócio, validação de ownership e persistência para a camada `service` (RT01).
2. No CRUD de eventos próprios (RF05), todo novo evento deve iniciar obrigatoriamente com status `RASCUNHO` e vinculado ao usuário autenticado como `organizador`.
3. Validar rigorosamente a RN02 na camada `service` usando `java.time`:
   - No evento: `dataFim >= dataInicio`.
   - Na atividade: `fim > inicio` e tanto `inicio` quanto `fim` dentro do período do evento (`dataInicio` a `dataFim`).
4. Controlar transições de status válidas (RF06) no `service`:
   - Publicar: permitido apenas de `RASCUNHO` para `PUBLICADO`.
   - Encerrar: permitido apenas de `PUBLICADO` para `ENCERRADO`.
5. No CRUD de atividades (RF07), vincular sempre a atividade ao evento próprio informado na rota e validar os campos obrigatórios (título, tipo, ministrante, início, fim, carga horária positiva e vagas positivas).
6. Na gestão de presenças (RF08), listar os inscritos da atividade e permitir marcar/atualizar o campo `presente` em lote via checkboxes, persistindo a confirmação via `service`.

### Segurança no Servidor (RS04, RS05, RS07)
7. Garantir que todas as rotas do módulo fiquem sob `/organizador/**` e restritas a usuários autenticados com papel `ROLE_ORGANIZADOR` (RS04, RS07).
8. Validar ownership no `service` (RS05) sempre a partir do usuário autenticado na sessão/contexto de segurança — nunca confiar em `organizadorId` enviado pela requisição. Qualquer tentativa de visualizar, editar, excluir, publicar, encerrar ou gerenciar atividades/presenças de evento pertencente a outro organizador deve lançar `AccessDeniedException` (resultando em HTTP 403).
9. Em operações envolvendo atividades ou presenças, validar também que a `atividadeId` pertence efetivamente ao `eventoId` informado na rota antes de executar qualquer leitura ou alteração.

### Interface Thymeleaf (RI01, RI02, RI03, RT03)
10. Criar todas as telas do módulo em `src/main/resources/templates/organizador/`, reutilizando obrigatoriamente o layout compartilhado `fragments/layout.html` (RI01).
11. Nos formulários de evento e atividade, utilizar DTOs com Bean Validation (RT03), `th:object`, `th:field` e exibição de mensagens de erro por campo com `th:errors` (RI02), mantendo o token CSRF automático via `th:action`.
12. Utilizar flash attributes (`RedirectAttributes`) para feedback claro de sucesso e erro após ações de criação, edição, exclusão, publicação, encerramento e salvamento de presenças (RI03).

## O que evitar
- Não confiar em IDs de organizador vindos de campos ocultos, query params ou corpo da requisição para checar permissão.
- Não colocar validações de RN02, transições de status ou checagem de ownership dentro de controllers, entidades ou templates Thymeleaf.
- Não permitir transições inválidas de status (ex.: publicar evento já `ENCERRADO` ou encerrar evento em `RASCUNHO`).
- Não alterar controllers, services, repositories ou templates já implementados do fluxo de Participante, Catálogo ou Certificado sem solicitação explícita.
