# EventIF — Sistema de Gestão de Eventos Acadêmicos

Sistema web desenvolvido para a disciplina **Tópicos em Java para a Web** (IFCE — Campus Maracanaú) em **Java 21**, **Spring Boot 3.5.16**, **Spring Data JPA**, **Spring Security 6**, **Thymeleaf** e **PostgreSQL 16**.

Permite divulgar eventos acadêmicos, gerenciar atividades, controlar inscrições e presença e emitir certificados imprimíveis e em PDF.

## Integrantes

- **Guilherme:** modelagem JPA, repositórios e paginação, regras de inscrição e certificado, catálogo público, detalhes do evento, "Minhas inscrições", certificado imprimível/PDF, Docker e `README.md`.
- **Leonel:** segurança (`Spring Security` + `BCrypt`), carga inicial (`DataLoader`), cadastro/login, administração de categorias e usuários, gestão de eventos/atividades, controle de presença e testes automatizados.

## Vídeo Explicativo

- **Link do vídeo:** `[INSERIR LINK DO VÍDEO ANTES DA TAG FINAL]`

---

## Pré-requisitos

**Para rodar com Docker (recomendado):**
- **Docker** e **Docker Compose** (`docker compose version`)
- **Git**

*(Não precisa instalar Java, Maven nem PostgreSQL: o Docker compila o projeto com JDK 21 e sobe o PostgreSQL 16 automaticamente.)*

**Para rodar localmente sem container da aplicação (opcional):**
- **Java 21 (JDK 21)** (`java -version`)
- **Docker** (para subir apenas o PostgreSQL 16)
- *O Maven já vem incluso no projeto (`.\mvnw.cmd` no Windows / `./mvnw` no Linux e macOS).*

---

## Como Subir o Projeto

### Opção 1 — Com Docker Compose (Mais simples)

1. Clone o repositório e entre na pasta:
   ```bash
   git clone https://github.com/GuilhermeVall/eventif_TJW.git
   cd eventif_TJW
   ```
2. Suba o banco de dados e a aplicação:
   ```bash
   docker compose up --build
   ```
   *(Para rodar em segundo plano, use `docker compose up -d --build`.)*
3. Quando aparecer `Started EventifApplication` nos logs, abra no navegador:
   - **URL de acesso:** http://localhost:8080

### Opção 2 — Banco no Docker + Aplicação local (Maven)

1. Suba apenas o PostgreSQL:
   ```bash
   docker compose up -d db
   ```
2. Rode a aplicação:
   - **Windows (PowerShell):**
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
   - **Linux / macOS:**
     ```bash
     ./mvnw spring-boot:run
     ```
3. Acesse no navegador: http://localhost:8080

### Comandos Úteis

```bash
# Rodar todos os testes automatizados (usa H2 em memória, sem precisar de banco externo)
.\mvnw.cmd test          # Windows
./mvnw test              # Linux / macOS

# Ver logs da aplicação e do banco
docker compose logs -f

# Parar os containers (mantendo os dados)
docker compose down

# Parar os containers e resetar o banco do zero
docker compose down -v
```

---

## Variáveis de Ambiente

O projeto já vem com valores padrão seguros para desenvolvimento local em `docker-compose.yml` e `src/main/resources/application.properties`. Nenhuma senha real é versionada no Git.

Se quiser personalizar, copie [`.env.example`](.env.example) para `.env` (ignorado pelo `.gitignore`):

| Variável      | Para que serve                                 | Padrão local | No container `app` |
|---------------|------------------------------------------------|--------------|--------------------|
| `APP_PORT`    | Porta HTTP da aplicação                        | `8080`       | `8080`             |
| `DB_HOST`     | Endereço do PostgreSQL                         | `localhost`  | `db`               |
| `DB_PORT`     | Porta do PostgreSQL (`5433` local → `5432` DB) | `5433`       | `5432`             |
| `DB_NAME`     | Nome do banco de dados                         | `eventif`    | `eventif`          |
| `DB_USER`     | Usuário do banco                               | `eventif_user` | `eventif_user`   |
| `DB_PASSWORD` | Senha do banco                                 | *(default local)* | *(herda do `.env`)* |
| `TZ`          | Fuso horário dos containers                    | `America/Fortaleza` | `America/Fortaleza` |

---

## Usuários de Teste

Ao subir pela primeira vez, o `DataLoader` cria automaticamente (sem duplicar ao reiniciar) **3 categorias**, **7 eventos com atividades** (3 publicados, 3 encerrados e 1 rascunho) e **5 usuários** com senha criptografada via **BCrypt**:

| Perfil                  | Role                | E-mail                         | Senha    | Para que testar |
|-------------------------|---------------------|--------------------------------|----------|-----------------|
| Administrador           | `ROLE_ADMIN`        | `admin@eventif.edu.br`         | `123456` | CRUD de categorias (`/admin/categorias`) e perfis de usuários (`/admin/usuarios`) |
| Organizador 1           | `ROLE_ORGANIZADOR`  | `organizador@eventif.edu.br`   | `123456` | Criar, editar, publicar, encerrar eventos, atividades e marcar presença |
| Organizador 2           | `ROLE_ORGANIZADOR`  | `organizador2@eventif.edu.br`  | `123456` | Dono de eventos próprios — permite testar **HTTP 403** ao tentar alterar evento de outro organizador |
| Participante 1          | `ROLE_PARTICIPANTE` | `participante@eventif.edu.br`  | `123456` | Inscrição, conflito de horário, cancelamento, "Minhas inscrições" e certificados prontos |
| Participante 2          | `ROLE_PARTICIPANTE` | `participante2@eventif.edu.br` | `123456` | Ocupa a vaga única da oficina esgotada, tem inscrição sem presença e permite testar **HTTP 403** no cancelamento de terceiros |

---

## Estrutura do Projeto (`br.edu.ifce.eventif`)

```text
src/
├── main/
│   ├── java/br/edu/ifce/eventif/
│   │   ├── config/        # Segurança (SecurityConfig) e carga inicial (DataLoader)
│   │   ├── controller/    # Controllers MVC (Auth, Admin, Organizador, Catálogo, Inscrições, Certificados)
│   │   ├── dto/           # Formulários com Bean Validation
│   │   ├── exception/     # Exceções de cadastro/autenticação
│   │   ├── model/         # 6 entidades JPA (Usuario, Perfil, Categoria, Evento, Atividade, Inscricao) + enums
│   │   ├── repository/    # Repositórios Spring Data JPA (consultas derivadas e paginação)
│   │   └── service/       # Regras de negócio, records DTO e exceções de domínio
│   └── resources/
│       ├── application.properties
│       └── templates/     # Telas Thymeleaf (fragments/layout, auth, admin, organizador, eventos, inscricoes, certificados, error/403)
└── test/
    ├── java/br/edu/ifce/eventif/  # Testes JUnit 5 + Mockito + MockMvc
    └── resources/                 # application.properties de teste (H2 em memória)
```

---

## Extras Implementados e Pendências

**Requisitos obrigatórios:** todos implementados (`RF01`–`RF14`, `RN01`–`RN07`, `RS01`–`RS07`, `RI01`–`RI03`, `RT01`–`RT05`).

**Extras (opcionais):**
- [x] **EX02 — Bloqueio de conflito de horários:** impede inscrição em atividades com horários sobrepostos.
- [x] **EX03 — Certificado em PDF:** download real em `application/pdf` via OpenPDF (`/certificados/eventos/{eventoId}/pdf`).
- [x] **EX04 — Testes automatizados (JUnit 5):** 22 testes unitários e de integração (`RegrasDeNegocioTest`, `CertificadoPdfServiceTest`, `OrganizadorFlowIntegrationTest`, `AdminFlowIntegrationTest`, `EventifApplicationTests`) rodando com H2 em memória.
- [ ] **EX01 — Lista de espera com promoção automática:** não implementado.
