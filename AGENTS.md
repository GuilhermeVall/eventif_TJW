# AGENTS.md — EventIF

## Visão Geral
Sistema web **EventIF** desenvolvido em dupla em **Java 21**, **Spring Boot**, **Spring Data JPA**, **Spring Security**, **Thymeleaf** e **PostgreSQL**.
Prazo final: **03/12/2026**.

## Ambiente e Banco de Dados
- Java 21 e Maven.
- PostgreSQL rodando via Docker Compose na porta local `5433` mapeada para `5432` no container (`localhost:5433/eventif`).
- Nunca colocar senhas reais no código ou no Git; usar variáveis de ambiente com defaults locais seguros.
- Nunca commitar `target/`, `.idea/`, `*.iml`, `.env` ou arquivos locais gerados.

## Divisão da Dupla
- **Pessoa B (Guilherme):** foco na modelagem JPA (`model` e `enums`), `repository` da frente, catálogo público paginado e filtrado, detalhes do evento com vagas restantes, inscrição/cancelamento, "Minhas inscrições", certificado imprimível, além de apoio em Docker (`Dockerfile` + `docker-compose.yml`) e `README.md`.
- **Pessoa A (Leonel):** foco em segurança (`SecurityFilterChain`, `UserDetailsService`, `BCrypt`), `DataInitializer` com `ADMIN`, layout/fragments Thymeleaf, autenticação/admin e CRUD de eventos/atividades + presença, com validação de propriedade (`403` quando aplicável).

## Regras de Trabalho com o Agente
- Trabalhar em etapas pequenas e verificáveis, mantendo a separação em camadas (`controller`, `service`, `repository`, `model`).
- Não alterar arquivos fora do escopo pedido sem avisar.
- Explicar claramente o que foi criado/modificado para que ambos dominem o código na arguição individual.
- Priorizar requisitos obrigatórios antes de funcionalidades extras.