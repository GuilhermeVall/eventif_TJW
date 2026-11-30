---
name: jpa-model-eventif
description: Cria e ajusta entidades JPA, enums e repositórios Spring Data JPA do EventIF seguindo Java 21, Bean Validation e restrições de domínio. Use ao modelar entidades, enums ou interfaces Repository.
---

# Skill: Modelagem JPA — EventIF

## Objetivo
Criar entidades JPA, enums e repositórios limpos e consistentes com Spring Boot e PostgreSQL.

## Instruções
1. Usar pacotes organizados (`model`, `model.enums`, `repository`).
2. Usar `java.time.LocalDate` ou `LocalDateTime` para datas e horários, e `@Enumerated(EnumType.STRING)` para enums.
3. Aplicar validações (`@NotBlank`, `@NotNull`, `@Email`, `@Positive`, conforme o campo).
4. Em inscrições, garantir unicidade entre usuário e atividade (`@UniqueConstraint(columnNames = {"usuario_id", "atividade_id"})`).
5. Criar interfaces `Repository` estendendo `JpaRepository`, aproveitando consultas derivadas e `Pageable` quando houver listagem paginada/filtrada.

## O que evitar
- Não colocar regra de negócio complexa dentro de entidade ou controller.
- Não usar `FetchType.EAGER` sem necessidade em coleções grandes.
- Não inventar campos ou tabelas fora do necessário sem sinalizar.