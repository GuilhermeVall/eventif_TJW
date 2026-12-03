# EventIF — Sistema de Gestão de Eventos Acadêmicos

Sistema web desenvolvido para a disciplina **Tópicos em Java para a Web** (IFCE — Campus Fortaleza) em **Java 21**, **Spring Boot 3.5.16**, **Spring Data JPA**, **Spring Security 6**, **Thymeleaf** e **PostgreSQL 16**, para divulgar eventos acadêmicos, gerenciar atividades, controlar inscrições/presença e emitir certificados imprimíveis.

## Integrantes

- **Guilherme** (Pessoa B): modelagem JPA, repositórios e paginação (`RT02`), regras de negócio de inscrições e certificado (`RN03`–`RN07`, `RS06`), catálogo público (`RF09`), detalhes do evento com vagas (`RF10`), inscrição/cancelamento (`RF11`–`RF12`), "Minhas inscrições" (`RF13`), certificado imprimível (`RF14`), Docker (`Dockerfile` + `docker-compose.yml`) e `README.md` (`RT05`).
- **Leonel** (Pessoa A): segurança (`SecurityFilterChain`, `CustomUserDetailsService`, `BCrypt`, `RS01`–`RS05`, `RS07`), `DataLoader` (`RT04`), autenticação/cadastro (`RF01`–`RF02`, `RN01`), administração (`RF03`–`RF04`) e CRUD de eventos/atividades + controle de presença (`RF05`–`RF08`, `RN02`).

## Vídeo Explicativo

- **Link do vídeo (máx. 10 min — YouTube não listado ou Google Drive):** `[INSERIR LINK DO VÍDEO ANTES DA TAG FINAL]`

---

## Pré-requisitos

### Para execução com Docker (Preferencial — recomendada na avaliação)
- **Docker** e **Docker Compose** (`docker compose version`)
- **Git**

> Não é necessário instalar Java, Maven ou PostgreSQL na máquina ao usar o Docker Compose: o `Dockerfile` multi-stage compila com **JDK 21** e empacota em **JRE 21 Alpine**, e o Compose sobe o **PostgreSQL 16** automaticamente.

### Para execução local fora do container (opcional)
- **Java 21 (JDK 21)** (`java -version`)
- **Docker** (apenas para subir o serviço `db` com PostgreSQL 16 na porta `5433`)
- *(O Maven já está incluso via `./mvnw` no Linux/macOS e `.\mvnw.cmd` no Windows)*

---

## Como Subir o Projeto

### Opção 1 — Tudo via Docker Compose (Preferencial)

1. Clone o repositório e entre na pasta:
   ```bash
   git clone https://github.com/GuilhermeVall/eventif_TJW.git
   cd eventif_TJW
   ```
2. Suba o banco PostgreSQL e a aplicação Spring Boot com um único comando:
   ```bash
   docker compose up --build
   ```
   *(Nas próximas execuções, se não houver alteração no código, basta `docker compose up` — ou `docker compose up -d` para rodar em segundo plano.)*
3. Aguarde o container `eventif-postgres` ficar saudável (`healthy`) e o Spring Boot iniciar (`Started EventifApplication`).
4. Acesse no navegador:
   - **URL de acesso:** http://localhost:8080 (ou http://localhost:8080/eventos)

### Opção 2 — Banco no Docker + Aplicação local (Maven / IDE)

1. Suba apenas o banco de dados PostgreSQL (porta `5433` no host → `5432` no container):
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
3. Acesse no navegador:
   - **URL de acesso:** http://localhost:8080

### Comandos Úteis

```bash
# Compilar e validar o projeto sem subir o servidor
.\mvnw.cmd clean test-compile    # Windows PowerShell
./mvnw clean test-compile        # Linux / macOS

# Executar testes automatizados (JUnit)
.\mvnw.cmd test                  # Windows PowerShell
./mvnw test                      # Linux / macOS

# Ver logs dos containers (banco e aplicação)
docker compose logs -f

# Parar os containers mantendo os dados no volume PostgreSQL
docker compose down

# Parar os containers e apagar o volume de dados (reset limpo do banco)
docker compose down -v
```

---

## Variáveis de Ambiente e Configurações

O `docker-compose.yml` e o `src/main/resources/application.properties` utilizam variáveis de ambiente com **defaults locais seguros para desenvolvimento** (nenhuma credencial real é versionada no Git).

Um arquivo modelo está disponível em [`.env.example`](.env.example). Para sobrescrever valores localmente, copie-o para `.env` (já listado no `.gitignore`):

| Variável      | Descrição                                                            | Default (host local) | No container `app` |
|---------------|----------------------------------------------------------------------|----------------------|--------------------|
| `APP_PORT`    | Porta HTTP da aplicação Spring Boot                                  | `8080`               | `8080`             |
| `DB_HOST`     | Host do PostgreSQL (`db` na rede interna `eventif-net` do Compose)   | `localhost`          | `db`               |
| `DB_PORT`     | Porta do PostgreSQL (`5433` no host mapeada para `5432` no container)| `5433`               | `5432`             |
| `DB_NAME`     | Nome do banco de dados                                               | `eventif`            | `eventif`          |
| `DB_USER`     | Usuário do banco de dados                                            | `eventif_user`       | `eventif_user`     |
| `DB_PASSWORD` | Senha do banco de dados (sobrescrever via `.env` ou ambiente)        | *(default local no compose/properties)* | *(herda do ambiente)* |
| `TZ`          | Fuso horário dos containers (garante horários corretos em `RN06`)    | `America/Fortaleza`  | `America/Fortaleza`|

---

## Usuários de Teste e Perfis (`RT04` / `RS07`)

Na inicialização da aplicação, a classe `DataLoader` cria automaticamente (de forma idempotente) os perfis, 3 categorias (`Tecnologia`, `Gestão e Inovação` e `Ciência e Pesquisa`), 7 eventos de exemplo cobrindo `PUBLICADO` (3), `ENCERRADO` (3 com múltiplas atividades e certificados prontos) e `RASCUNHO` (1) — incluindo uma atividade com vagas esgotadas para demonstrar `RN05` e inscrições com/sem presença nos eventos encerrados para demonstrar `RF13`, `RF14`/`RN07` e `EX03` — além dos usuários abaixo com senha criptografada via **BCrypt**:

| Perfil                  | Role                | E-mail de teste                | Senha de teste |
|-------------------------|---------------------|--------------------------------|----------------|
| Administrador           | `ROLE_ADMIN`        | `admin@eventif.edu.br`         | `123456`       |
| Organizador (Principal) | `ROLE_ORGANIZADOR`  | `organizador@eventif.edu.br`   | `123456`       |
| Organizador Secundário* | `ROLE_ORGANIZADOR`  | `organizador2@eventif.edu.br`  | `123456`       |
| Participante            | `ROLE_PARTICIPANTE` | `participante@eventif.edu.br`  | `123456`       |
| Participante Secundário | `ROLE_PARTICIPANTE` | `participante2@eventif.edu.br` | `123456`       |

> *\*`organizador2@eventif.edu.br` permite testar `RS05` (HTTP 403 ao tentar alterar evento de outro organizador). `participante2@eventif.edu.br` ocupa a vaga única da "Oficina Exclusiva de Arquitetura em Nuvem" (`RN05`), possui inscrição sem presença em evento encerrado (`RN07` negativo) e permite testar `RS06` (HTTP 403 ao tentar cancelar inscrição de outro participante).*

---

## Visão Geral da Estrutura do Projeto (`br.edu.ifce.eventif`)

```text
src/
├── main/
│   ├── java/br/edu/ifce/eventif/
│   │   ├── EventifApplication.java
│   │   ├── config/                # SecurityConfig (SecurityFilterChain + BCrypt) e DataLoader (seed RT04)
│   │   ├── controller/            # Controllers MVC finos (Auth, AdminCategoria, AdminUsuario, Catalogo, Inscricao, Certificado, OrganizadorEvento, OrganizadorAtividade)
│   │   ├── dto/                   # DTOs de formulários com Bean Validation (CadastroUsuarioDTO, CategoriaFormDTO, EventoFormDTO, AtividadeFormDTO)
│   │   ├── exception/             # Exceções de autenticação/cadastro (EmailJaCadastradoException)
│   │   ├── model/                 # Entidades JPA (Usuario, Perfil, Categoria, Evento, Atividade, Inscricao)
│   │   │   └── enums/             # StatusEvento (RASCUNHO, PUBLICADO, ENCERRADO), TipoAtividade (PALESTRA, MINICURSO, OFICINA)
│   │   ├── repository/            # Interfaces Spring Data JPA com consultas derivadas e paginação (Pageable)
│   │   └── service/               # Regras de negócio RN01–RN07 + EX02/EX03 (AdminCategoria, AdminUsuario, Catalogo, Inscricao, Certificado, CertificadoPdf, Usuario, CustomUserDetails, OrganizadorEvento, OrganizadorAtividade)
│   │       ├── dto/               # Records Java 21 (AdminUsuarioResumo, AtividadeResumo, EventoDetalhes, MinhaInscricaoResumo, DadosCertificado, OrganizadorAtividadeResumo)
│   │       └── exception/         # Exceções de domínio (RegraDeNegocioException, RecursoNaoEncontradoException)
│   └── resources/
│       ├── application.properties # Configuração Spring Boot + PostgreSQL via variáveis de ambiente
│       └── templates/             # Views Thymeleaf (fragments/layout, auth/, admin/, eventos/, inscricoes/, certificados/, organizador/, error/403)
└── test/
    ├── java/br/edu/ifce/eventif/  # Testes JUnit (EventifApplicationTests, RegrasDeNegocioTest, CertificadoPdfServiceTest, OrganizadorFlowIntegrationTest, AdminFlowIntegrationTest)
    └── resources/                 # application.properties de testes (H2 em memória)
```

---

## Extras Implementados e Pendências

### Requisitos Obrigatórios
- [x] **Modelo JPA e Repositórios (`RT02`, `RT03`):** 6 entidades, enums em `EnumType.STRING`, Bean Validation, restrição única `(usuario_id, atividade_id)`, consultas derivadas e paginação com `Pageable`.
- [x] **Segurança e Acesso (`RF01`, `RF02`, `RN01`, `RS01`–`RS04`, `RS07`, `RT04`):** `SecurityFilterChain`, `CustomUserDetailsService`, `BCryptPasswordEncoder`, login/cadastro próprio e `DataLoader`.
- [x] **Administração (`RF03`–`RF04`, Tela 10):** CRUD de categorias e listagem de usuários com concessão/remoção do perfil `ROLE_ORGANIZADOR`.
- [x] **Organizador (`RF05`–`RF08`, `RN02`, `RS05`):** CRUD de eventos próprios, publicar/encerrar, CRUD de atividades, lista de inscritos/presença e bloqueio `403` para eventos de outro organizador.
- [x] **Participante e Catálogo (`RF09`–`RF14`, `RN03`–`RN07`, `RS06`):** catálogo público paginado com filtro por categoria, detalhes do evento com vagas restantes, inscrição/cancelamento, "Minhas inscrições" e certificado imprimível (`@media print`).
- [x] **Docker e Documentação (`RT05`):** `Dockerfile` multi-stage, `docker-compose.yml` completo (`db` + `app`), `.env.example` e `README.md`.

### Funcionalidades Extras (Opcionais)
- [ ] **EX01** — Lista de espera com promoção automática no cancelamento *(não implementado)*
- [x] **EX02** — Impedir inscrição em atividades com horários sobrepostos (validação de conflito de intervalo `[inicio, fim)` em `InscricaoService` + consulta derivada em `InscricaoRepository`)
- [x] **EX03** — Certificado em PDF (geração server-side com OpenPDF em `GET /certificados/eventos/{eventoId}/pdf`, validando `RN07` e `RS06`)
- [x] **EX04** — Testes automatizados (JUnit) de regras de negócio (`RegrasDeNegocioTest` cobrindo `RN01`, `RN02`, `RN04`, `RN05`, `RS05` + testes de integração `OrganizadorFlowIntegrationTest` e `AdminFlowIntegrationTest` com H2 em memória)
