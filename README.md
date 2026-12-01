# EventIF — Sistema de Gestão de Eventos Acadêmicos

Sistema web desenvolvido para a disciplina **Tópicos em Java para a Web** (IFCE — Campus Fortaleza) para divulgar eventos acadêmicos, gerenciar atividades, controlar inscrições/presença e emitir certificados imprimíveis.

## Integrantes

- **Guilherme** (Pessoa B): modelagem JPA, repositórios e paginação, regras de negócio de inscrições e certificado (`RN03`–`RN07`), catálogo público, detalhes do evento, "Minhas inscrições", certificado imprimível, Docker e `README.md`.
- **Leonel** (Pessoa A): segurança (`SecurityFilterChain`, `UserDetailsService`, `BCrypt`), `DataInitializer` (`RT04`), autenticação/administração (`RF01`–`RF04`) e CRUD de eventos/atividades + controle de presença (`RF05`–`RF08`, `RS05`).

## Vídeo Explicativo

- **Link do vídeo:** `[INSERIR LINK DO YOUTUBE NÃO LISTADO OU GOOGLE DRIVE ANTES DA TAG FINAL]`

---

## Pré-requisitos

- **Docker** e **Docker Compose** (recomendado — sobe PostgreSQL 16 + aplicação sem precisar instalar Java ou banco localmente)
- Para execução local fora do container: **Java 21 (JDK 21)** e **Git** *(o Maven já vem embutido via `./mvnw` / `.\mvnw.cmd`)*
- **Banco de dados:** PostgreSQL 16 (provisionado automaticamente pelo `docker-compose.yml`)

---

## Variáveis de Ambiente e Configurações

O projeto utiliza variáveis de ambiente com **defaults locais seguros para desenvolvimento** definidos em `docker-compose.yml` e `src/main/resources/application.properties`. **Nunca versione arquivos `.env` reais nem credenciais reais no Git.**

Um modelo pronto está disponível em [`.env.example`](.env.example). Caso queira personalizar localmente, copie-o para `.env` (já ignorado pelo `.gitignore`):

| Variável      | Descrição                                                          | Default (local) | No container `app` |
|---------------|--------------------------------------------------------------------|-----------------|--------------------|
| `APP_PORT`    | Porta HTTP da aplicação Spring Boot                                | `8080`          | `8080`             |
| `DB_HOST`     | Host do PostgreSQL                                                 | `localhost`     | `db`               |
| `DB_PORT`     | Porta do PostgreSQL (`5433` no host mapeada para `5432` no container) | `5433`       | `5432`             |
| `DB_NAME`     | Nome do banco de dados                                             | `eventif`       | `eventif`          |
| `DB_USER`     | Usuário do banco de dados                                          | `eventif_user`  | `eventif_user`     |
| `DB_PASSWORD` | Senha do banco de dados (sobrescrever via `.env`/ambiente se desejar) | *(default local no compose/properties)* | *(herda do ambiente)* |

---

## Como Subir o Projeto

### Opção 1 — Execução completa com Docker Compose (Preferencial)

Sobe o **PostgreSQL 16** (com `healthcheck`) e a **aplicação Spring Boot** (empacotada via `Dockerfile` multi-stage JDK 21 → JRE 21 Alpine):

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
# Compilar e verificar o projeto sem subir o servidor
./mvnw clean test-compile        # Linux/macOS
.\mvnw.cmd clean test-compile    # Windows PowerShell

# Ver logs dos containers
docker compose logs -f

# Parar os containers mantendo os dados do banco
docker compose down

# Parar os containers e limpar o volume de dados (reset do banco)
docker compose down -v
```

---

## Usuários de Teste e Perfis (`RT04`)

Na inicialização, a classe `DataLoader` cria automaticamente (de forma idempotente) os perfis, 2 categorias (`Tecnologia` e `Gestão e Inovação`), 3 eventos de exemplo com atividades e 1 usuário de teste para cada perfil (senhas armazenadas com hash **BCrypt**):

| Perfil        | Role                 | E-mail de teste              | Senha de teste |
|---------------|----------------------|------------------------------|----------------|
| Administrador | `ROLE_ADMIN`         | `admin@eventif.edu.br`       | `123456`       |
| Organizador   | `ROLE_ORGANIZADOR`   | `organizador@eventif.edu.br` | `123456`       |
| Participante  | `ROLE_PARTICIPANTE`  | `participante@eventif.edu.br`| `123456`       |

> *Credenciais exclusivas para ambiente local de testes/avaliação, conforme exigido em `RT04` e Seção 10.3.*

---

## Visão Geral da Estrutura do Projeto (`br.edu.ifce.eventif`)

```text
src/
├── main/
│   ├── java/br/edu/ifce/eventif/
│   │   ├── EventifApplication.java
│   │   ├── config/                # SecurityConfig (SecurityFilterChain + BCrypt) e DataLoader (seed RT04)
│   │   ├── controller/            # AuthController, CatalogoController, InscricaoController, CertificadoController
│   │   ├── dto/                   # DTOs de formulários (CadastroUsuarioDTO)
│   │   ├── exception/             # Exceções de autenticação/cadastro (EmailJaCadastradoException)
│   │   ├── model/                 # Entidades JPA (Usuario, Perfil, Categoria, Evento, Atividade, Inscricao)
│   │   │   └── enums/             # StatusEvento, TipoAtividade
│   │   ├── repository/            # Interfaces Spring Data JPA (consultas derivadas e Pageable)
│   │   └── service/               # Regras de negócio (CatalogoService, InscricaoService, CertificadoService, UsuarioService, CustomUserDetailsService)
│   │       ├── dto/               # Records Java 21 (AtividadeResumo, EventoDetalhes, MinhaInscricaoResumo, DadosCertificado)
│   │       └── exception/         # Exceções de domínio (RegraDeNegocioException, RecursoNaoEncontradoException)
│   └── resources/
│       ├── application.properties # Configuração Spring Boot + PostgreSQL via variáveis de ambiente
│       └── templates/             # Views Thymeleaf (fragments/layout, auth/, eventos/, inscricoes/, certificados/)
└── test/
    └── java/br/edu/ifce/eventif/  # Testes automatizados (JUnit)
```

---

## Requisitos e Extras — Status Atual

### Requisitos Obrigatórios
- [x] Modelagem das 6 entidades JPA, enums (`EnumType.STRING`), Bean Validation e restrição única `(usuario_id, atividade_id)`
- [x] Repositórios Spring Data JPA com consultas derivadas e paginação (`RT02`)
- [x] Segurança (`SecurityFilterChain`, `CustomUserDetailsService`, `BCrypt`), login/cadastro público (`RF01`–`RF02`, `RN01`) e `DataLoader` (`RT04`)
- [x] Regras de negócio `RN03`–`RN07` e isolamento por sessão `RS06` na camada `service`
- [x] Catálogo público paginado com filtro por categoria (`RF09`), detalhes do evento com vagas (`RF10`), inscrição/cancelamento (`RF11`–`RF12`), "Minhas inscrições" (`RF13`) e certificado imprimível com `@media print` (`RF14`)
- [x] `Dockerfile` multi-stage, `docker-compose.yml` completo (`db` + `app`), `.env.example` e `README.md` (`RT05`)
- [ ] CRUD de Admin (`RF03`–`RF04`) e CRUD de Organizador + controle de presença (`RF05`–`RF08`, `RN02`, `RS05`) — em andamento na frente da Pessoa A (Leonel)

### Funcionalidades Extras (Opcionais)
- [ ] **EX01** — Lista de espera com promoção automática no cancelamento *(pendente)*
- [ ] **EX02** — Impedir inscrição em atividades com horários sobrepostos *(pendente)*
- [ ] **EX03** — Certificado em PDF *(pendente — atualmente via impressão `@media print` do navegador)*
- [ ] **EX04** — Testes automatizados (JUnit) de pelo menos 3 regras de negócio *(planejado após fechamento dos requisitos obrigatórios)*
