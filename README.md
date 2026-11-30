# EventIF

Sistema web para gestão de eventos acadêmicos, atividades, inscrições e emissão de certificados, desenvolvido em dupla com **Java 21**, **Spring Boot 3.5.16**, **Spring Data JPA**, **Spring Security**, **Thymeleaf** e **PostgreSQL**.

---

## Tecnologias Utilizadas

- **Java 21**
- **Spring Boot 3.5.16** (`spring-boot-starter-web`, `data-jpa`, `security`, `thymeleaf`, `validation`)
- **PostgreSQL 16** (via Docker Compose)
- **Maven Wrapper** (`mvnw` / `mvnw.cmd`)
- **SpringDoc OpenAPI** (`2.8.17`)

---

## Pré-requisitos

Antes de rodar o projeto, certifique-se de ter instalado:

- **JDK 21** (`java -version`)
- **Docker** e **Docker Compose** (`docker compose version`)
- **Git**

> Não é necessário ter o Maven instalado globalmente: o projeto já inclui o Maven Wrapper (`./mvnw` no Linux/macOS e `.\mvnw.cmd` no Windows).

---

## Variáveis de Ambiente

O `docker-compose.yml` e o `src/main/resources/application.properties` utilizam variáveis de ambiente com **defaults locais de desenvolvimento** (nunca versione senhas reais ou arquivos `.env` no Git).

| Variável      | Descrição                                   | Default local |
|---------------|---------------------------------------------|---------------|
| `DB_PORT`     | Porta local mapeada para o PostgreSQL       | `5433`        |
| `DB_NAME`     | Nome do banco de dados                      | `eventif`     |
| `DB_USER`     | Usuário do banco de dados                   | `eventif_user`|
| `DB_PASSWORD` | Senha local de desenvolvimento (definir via ambiente em produção) | *(default local no compose/properties)* |

> O arquivo `.env` já está listado no `.gitignore`. Se quiser sobrescrever os valores localmente, exporte as variáveis no terminal ou use um `.env` local (nunca commitado).

---

## Como Rodar o Projeto Localmente

### 1. Clonar o repositório
```bash
git clone https://github.com/GuilhermeVall/eventif_TJW.git
cd eventif_TJW
```

### 2. Subir o banco de dados PostgreSQL via Docker Compose
```bash
docker compose up -d
```

Verifique se o container `eventif-postgres` está rodando:
```bash
docker compose ps
```

- O PostgreSQL fica acessível em `localhost:5433` (porta `5433` da máquina mapeada para a `5432` do container, evitando conflito com eventuais instalações locais).

### 3. Compilar o projeto (opcional, para validar dependências)
**Windows (PowerShell):**
```powershell
.\mvnw.cmd clean test-compile
```

**Linux / macOS:**
```bash
./mvnw clean test-compile
```

### 4. Executar a aplicação Spring Boot
**Windows (PowerShell):**
```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

Ao iniciar:
- O Hibernate (`spring.jpa.hibernate.ddl-auto=update`) cria/atualiza automaticamente as tabelas no PostgreSQL: `perfis`, `usuarios`, `usuario_perfis`, `categorias`, `eventos`, `atividades` e `inscricoes`.
- A aplicação sobe em **`http://localhost:8080`**.

> **Nota sobre o estado atual do projeto:** como o `spring-boot-starter-security` já está ativo e a configuração customizada (`SecurityFilterChain` + `DataInitializer`) ainda será adicionada na próxima etapa, ao acessar `http://localhost:8080` o Spring Security exibirá a tela padrão de login (usuário `user` e senha temporária impressa no console de inicialização).

---

## Comandos Úteis

- **Parar os containers (mantendo os dados do banco):**
  ```bash
  docker compose down
  ```
- **Parar os containers e apagar o volume de dados do banco (reset limpo):**
  ```bash
  docker compose down -v
  ```
- **Ver logs do PostgreSQL:**
  ```bash
  docker compose logs -f db
  ```

---

## Estrutura de Pacotes (`br.edu.ifce.eventif`)

```text
src/main/java/br/edu/ifce/eventif/
├── EventifApplication.java
├── config/          # Configurações (ex.: Spring Security, DataInitializer)
├── controller/      # Controllers MVC (Thymeleaf)
├── model/           # Entidades JPA (Usuario, Perfil, Categoria, Evento, Atividade, Inscricao)
│   └── enums/       # StatusEvento, TipoAtividade
├── repository/      # Interfaces Spring Data JPA (consultas derivadas e paginação)
└── service/         # Regras de negócio
```

---

## Estado Atual da Implementação

- [x] Base Spring Boot **3.5.16** + Java 21 + Docker Compose (PostgreSQL 16 na porta `5433`)
- [x] Enums (`StatusEvento`, `TipoAtividade`) e 6 entidades JPA com Bean Validation e restrição única `(usuario_id, atividade_id)`
- [x] Repositórios Spring Data JPA com consultas derivadas e paginação (`Pageable`)
- [ ] Segurança (`SecurityFilterChain`, `UserDetailsService`, `BCrypt`) e `DataInitializer`
- [ ] Telas Thymeleaf, catálogo público, inscrições, CRUD de eventos/atividades, presença e certificado imprimível
- [ ] `Dockerfile` multi-stage para empacotamento da aplicação
