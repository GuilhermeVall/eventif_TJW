---
name: docker-readme-eventif
description: Configura ou revisa Dockerfile, docker-compose.yml e README.md do EventIF para execução reprodutível do projeto. Use ao mexer em Docker ou documentação de subida do sistema.
---

# Skill: Docker e README — EventIF

## Objetivo
Garantir que o projeto suba de forma clara e reproduzível conforme o `README.md`, sem expor credenciais reais.

## Instruções
1. Manter o PostgreSQL configurado de forma consistente e usar variáveis de ambiente em vez de senhas fixas no repositório.
2. Ao empacotar a aplicação Spring Boot em container, usar multi-stage build (Maven build com JDK 21 + runtime enxuto JRE/JDK 21).
3. Documentar no `README.md` o passo a passo exato para subir o ambiente e acessar a aplicação.

## O que evitar
- Não deixar senhas reais hardcoded em `docker-compose.yml` ou `README.md`.
- Não deixar o projeto depender de passos manuais ocultos que não estejam descritos no `README.md`.