# EventIF — Sistema de Gestão de Eventos Acadêmicos

Sistema web desenvolvido para a disciplina **Tópicos em Java para a Web** (IFCE — Campus Fortaleza) em **Java 21**, **Spring Boot 3.5.16**, **Spring Data JPA**, **Spring Security 6**, **Thymeleaf** e **PostgreSQL 16**, para divulgar eventos acadêmicos, gerenciar atividades, controlar inscrições/presença e emitir certificados imprimíveis.

## Integrantes

- **Leonel** (Pessoa A): segurança (`SecurityFilterChain`, `UserDetailsService`, `BCrypt`), `DataLoader` (`RT04`), autenticação e administração (`RF01`–`RF04`), CRUD de eventos/atividades, controle de presença (`RF05`–`RF08`, `RN02`, `RS05`) e testes de integração.
- **Guilherme** (Pessoa B): modelagem JPA, repositórios e paginação (`RT02`), layout base, regras de negócio de inscrições e certificado (`RN03`–`RN07`, `RS06`), catálogo público, detalhes do evento, "Minhas inscrições", certificado imprimível (`RF09`–`RF14`), Docker e `README.md`.

## Vídeo Explicativo

- **Link do vídeo:** `[INSERIR_LINK_DO_VIDEO_AQUI]`

---

## Pré-requisitos

- **Docker** (24+) e **Docker Compose** (v2+) — *recomendado: sobe PostgreSQL 16 + aplicação Spring Boot sem precisar instalar Java ou banco localmente*
- **Para execução local fora do container:** **Java 21 (JDK 21)** e **Git** *(o Maven já vem embutido via `./mvnw` / `.\mvnw.cmd`)*
- **Banco de dados:** **PostgreSQL 16** (provisionado automaticamente pelo `docker-compose.yml`; H2 não é utilizado em produção/Docker)

---

## Variáveis de Ambiente e Configurações

O projeto utiliza variáveis de ambiente com **defaults locais seguros para desenvolvimento** definidos em `docker-compose.yml` e `src/main/resources/application.properties`. **Nunca versione arquivos `.env` reais nem credenciais reais no Git.**

Um modelo pronto está disponível em [`.env.example`](.env.example). Caso queira personalizar localmente, copie-o para `.env` (ignorado pelo `.gitignore`):

| Variável      | Descrição                                                             | Default (local)                         | No container `app`      |
|---------------|-----------------------------------------------------------------------|-----------------------------------------|-------------------------|
| `APP_PORT`    | Porta HTTP da aplicação Spring Boot                                   | `8080`                                  | `8080`                  |
| `DB_HOST`     | Host do PostgreSQL                                                    | `localhost`                             | `db`                    |
| `DB_PORT`     | Porta do PostgreSQL (`5433` no host mapeada para `5432` no container) | `5433`                                  | `5432`                  |
| `DB_NAME`     | Nome do banco de dados                                                | `eventif`                               | `eventif`               |
| `DB_USER`     | Usuário do banco de dados                                             | `eventif_user`                          | `eventif_user`          |
| `DB_PASSWORD` | Senha do banco de dados (sobrescrever via `.env`/ambiente se desejar) | *(default local no compose/properties)* | *(herda do ambiente)*   |

---

## Como Subir o Projeto

### Opção 1 — Execução completa com Docker Compose (Preferencial)

Sobe o **PostgreSQL 16** (com `healthcheck`) e a **aplicação Spring Boot** (empacotada automaticamente via `Dockerfile` multi-stage `maven:3.9-eclipse-temurin-21-alpine` → `eclipse-temurin:21-jre-alpine`, sem necessidade de rodar `mvn package` antes):

```bash
git clone https://github.com/GuilhermeVall/eventif_TJW.git
cd eventif_TJW
docker compose up --build
```

Para rodar em segundo plano:
```bash
docker compose up -d --build
```

### Opção 2 — Banco no Docker + Aplicação local (Maven / IDE)

Útil durante o desenvolvimento com hot-reload:

1. Suba apenas o PostgreSQL:
   ```bash
   docker compose up -d db
   ```
2. Execute a aplicação Spring Boot:
   - **Windows (PowerShell):**
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
   - **Linux / macOS:**
     ```bash
     ./mvnw spring-boot:run
     ```

### URL de Acesso

- **Aplicação web:** http://localhost:8080 (ou http://localhost:8080/eventos)

### Comandos Úteis

```bash
# Compilar e rodar a suíte de testes automatizados (usa H2 em memória e Mockito, sem depender de banco externo)
./mvnw test                      # Linux/macOS
.\mvnw.cmd test                  # Windows PowerShell

# Empacotar o JAR sem rodar testes
./mvnw clean package -DskipTests # Linux/macOS
.\mvnw.cmd clean package -DskipTests # Windows PowerShell

# Ver logs dos containers
docker compose logs -f

# Parar os containers mantendo os dados do banco
docker compose down

# Parar os containers e limpar o volume de dados (reset limpo do banco)
docker compose down -v
```

---

## Usuários de Teste e Perfis (`RT04`)

Na inicialização, a classe `DataLoader` cria automaticamente (de forma idempotente, sem duplicar registros ao reiniciar) os 3 perfis (`ROLE_ADMIN`, `ROLE_ORGANIZADOR`, `ROLE_PARTICIPANTE`), 2 categorias (`Tecnologia` e `Gestão e Inovação`), **4 eventos de exemplo com atividades** e **4 usuários de teste** (senhas armazenadas com hash **BCrypt**):

| Perfil          | Role                | E-mail de teste               | Senha de teste | Observação / Eventos iniciais |
|-----------------|---------------------|-------------------------------|----------------|-------------------------------|
| Administrador   | `ROLE_ADMIN`        | `admin@eventif.edu.br`        | `123456`       | Gestão de categorias (`/admin/categorias`) e usuários (`/admin/usuarios`) |
| Organizador 1   | `ROLE_ORGANIZADOR`  | `organizador@eventif.edu.br`  | `123456`       | *Semana de Tecnologia do IFCE* (`PUBLICADO`), *Fórum de Gestão e Inovação* (`PUBLICADO`), *Encontro de Extensão e Cultura* (`ENCERRADO`) |
| Organizador 2   | `ROLE_ORGANIZADOR`  | `organizador2@eventif.edu.br` | `123456`       | *Mostra de Projetos Integradores* (`PUBLICADO`) — usado para demonstrar **HTTP 403 (`RS05`)** ao tentar editar evento de outro organizador trocando o ID na URL |
| Participante    | `ROLE_PARTICIPANTE` | `participante@eventif.edu.br` | `123456`       | Inscrição em atividades, cancelamento, "Minhas inscrições" e certificado |

> *Credenciais exclusivas para ambiente local de testes/avaliação, conforme exigido em `RT04` e Seção 10.3.*

---

## Visão Geral da Estrutura do Projeto (`br.edu.ifce.eventif`)

```text
src/
├── main/
│   ├── java/br/edu/ifce/eventif/
│   │   ├── EventifApplication.java
│   │   ├── config/                # SecurityConfig (SecurityFilterChain + BCrypt) e DataLoader (seed RT04)
│   │   ├── controller/            # AuthController, AdminCategoriaController, AdminUsuarioController,
│   │   │                          # OrganizadorEventoController, OrganizadorAtividadeController,
│   │   │                          # CatalogoController, InscricaoController, CertificadoController
│   │   ├── dto/                   # DTOs de formulários com Bean Validation (CadastroUsuarioDTO, CategoriaFormDTO,
│   │   │                          # EventoFormDTO, AtividadeFormDTO)
│   │   ├── exception/             # Exceções de autenticação/cadastro (EmailJaCadastradoException)
│   │   ├── model/                 # Entidades JPA (Usuario, Perfil, Categoria, Evento, Atividade, Inscricao)
│   │   │   └── enums/             # StatusEvento, TipoAtividade
│   │   ├── repository/            # Interfaces Spring Data JPA (consultas derivadas, @EntityGraph e Pageable)
│   │   └── service/               # Regras de negócio (CustomUserDetailsService, UsuarioService,
│   │       │                      # AdminCategoriaService, AdminUsuarioService, OrganizadorEventoService,
│   │       │                      # OrganizadorAtividadeService, CatalogoService, InscricaoService, CertificadoService)
│   │       ├── dto/               # Records Java 21 (AtividadeResumo, EventoDetalhes, MinhaInscricaoResumo,
│   │       │                      # DadosCertificado, OrganizadorAtividadeResumo, AdminUsuarioResumo)
│   │       └── exception/         # Exceções de domínio (RegraDeNegocioException, RecursoNaoEncontradoException)
│   └── resources/
│       ├── application.properties # Configuração Spring Boot + PostgreSQL via variáveis de ambiente
│       └── templates/             # Views Thymeleaf (fragments/layout.html, auth/, admin/, organizador/,
│                                  # eventos/, inscricoes/, certificados/, error/403.html)
└── test/
    ├── java/br/edu/ifce/eventif/  # RegrasDeNegocioTest, OrganizadorFlowIntegrationTest, AdminFlowIntegrationTest, EventifApplicationTests
    └── resources/
        └── application.properties # H2 em memória (MODE=PostgreSQL) exclusivo para o escopo de teste
```

---

## Extras Implementados e Pendências

### Requisitos Obrigatórios (Todos Implementados)
- [x] Modelagem das 6 entidades JPA, enums (`EnumType.STRING`), Bean Validation (`RT03`) e restrição única `(usuario_id, atividade_id)`
- [x] Repositórios Spring Data JPA com consultas derivadas, `@EntityGraph` e paginação (`RT02`)
- [x] Segurança (`SecurityFilterChain`, `CustomUserDetailsService`, `BCrypt`, `CSRF`, página `error/403.html`), login/cadastro público (`RF01`–`RF02`, `RN01`) e `DataLoader` idempotente com 2 organizadores (`RT04`)
- [x] Administração: CRUD de categorias (`RF03`) e gestão de usuários com concessão/revogação de `ROLE_ORGANIZADOR` (`RF04`)
- [x] Organizador: CRUD de eventos próprios em `RASCUNHO` (`RF05`), publicação/encerramento (`RF06`), CRUD de atividades (`RF07`), lista de inscritos e marcação de presença em lote (`RF08`), validação de datas (`RN02`) e proteção de ownership com HTTP 403 (`RS05`)
- [x] Participante e Catálogo: catálogo público paginado com filtro por categoria (`RF09`), detalhes do evento com vagas restantes (`RF10`), inscrição/cancelamento (`RF11`–`RF12`, `RN03`–`RN06`, `RS06`), "Minhas inscrições" (`RF13`) e certificado imprimível com `@media print` (`RF14`, `RN07`)
- [x] `Dockerfile` multi-stage, `docker-compose.yml` completo (`db` + `app`), `.env.example` e `README.md` (`RT05`)

### Funcionalidades Extras (Opcionais)
- [x] **EX04** — Testes automatizados com **JUnit 5 + Mockito + MockMvc** usando **H2 em memória** apenas no escopo de teste (`src/test/resources/application.properties`), executáveis sem banco externo via `./mvnw test` (Linux/macOS) ou `.\mvnw.cmd test` (Windows):
  - **Testes unitários (`RegrasDeNegocioTest`):** `RN01` (impedir e-mail duplicado no cadastro público e criação com `BCrypt`/`ROLE_PARTICIPANTE`), `RN02` (`dataFim < dataInicio` em evento e `fim <= inicio` ou fora do período do evento em atividade), `RS05` (`AccessDeniedException` ao tentar editar/encerrar evento de outro organizador), `RN04` (impedir inscrição duplicada) e `RN05` (impedir inscrição sem vagas).
  - **Testes de integração (`OrganizadorFlowIntegrationTest` e `AdminFlowIntegrationTest`):** autorização `RS04`/`RS05` (HTTP 403 em todas as rotas de terceiros e IDOR), `RF03`–`RF08`, binding de `LocalDateTime`, marcação/desmarcação de presenças e integração com `CatalogoService`, `InscricaoService` e `CertificadoService`.
- [ ] **EX01** — Lista de espera com promoção automática no cancelamento *(pendente / não implementado)*
- [ ] **EX02** — Impedir inscrição em atividades com horários sobrepostos *(pendente / não implementado)*
- [ ] **EX03** — Certificado em PDF nativo *(pendente — emissão disponível via página imprimível `@media print` do navegador)*
