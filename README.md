# 🎬 O Que Assistir Hoje?

API REST para recomendação e gerenciamento de filmes, permitindo sortear títulos aleatórios (com filtros por gênero e duração), cadastrar e atualizar filmes, registrar avaliações e consultar o ranking dos mais bem avaliados.

Projeto desenvolvido como desafio prático em Java e Spring Boot (roteiro e avaliação disponíveis em [`doc/`](doc/)).

---

## 🛠️ Tecnologias

- **Java 17** & **Spring Boot 4.2.0** (Web MVC, Data JPA, Bean Validation)
- **PostgreSQL 18** (via Docker Compose)
- **Flyway** (migrations versionadas em `src/main/resources/db/migration`)
- **SpringDoc OpenAPI** (Swagger UI)
- **JUnit 5**, **Mockito** & **MockMvc**

---

## 🚀 Como executar

Todos os comandos abaixo devem ser executados dentro do diretório do projeto (`o-que-assistir-hoje/`):

```bash
cd o-que-assistir-hoje
```

### 1. Configure as variáveis de ambiente

Copie o arquivo de exemplo e preencha os valores:

```bash
cp .env.example .env
```

Variáveis esperadas no `.env`:

| Variável | Descrição | Exemplo |
|---|---|---|
| `DB_USER` | Usuário do PostgreSQL | `postgres` |
| `DB_PASSWORD` | Senha do PostgreSQL | `postgres` |
| `DB_NAME` | Nome do banco de dados | `o_que_assistir_hoje` |
| `DB_HOST` | Host e porta do banco (para execução local) | `localhost:5433` |
| `LOCAL_HOST_WEB` | Origem permitida no CORS (front-end) | `http://localhost:5173` |

### 2. Suba a aplicação

**Opção 1: banco no Docker + aplicação local**

```bash
docker compose up -d db
./mvnw spring-boot:run
```

**Opção 2: ambiente de desenvolvimento em container (devcontainer)**

O serviço `app` usa o `Dockerfile.dev`, que apenas mantém o container ativo para o editor se conectar. Depois de conectar, a aplicação precisa ser iniciada dentro dele:

```bash
docker compose up -d
docker compose exec app ./mvnw spring-boot:run
```

As migrations do Flyway (`V1` a `V5`) criam as tabelas e inserem os filmes iniciais automaticamente na inicialização.

### 3. Documentação interativa (Swagger)

Com a aplicação no ar, acesse:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`

---

## 📌 Endpoints principais

### Filmes (`/filmes`)

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/filmes/sorteio` | Sorteia um filme aleatório (filtros opcionais: `genero`, `duracaoMaxima`) |
| `GET` | `/filmes?genero={genero}` | Lista filmes filtrados por gênero |
| `GET` | `/filmes/todos` | Lista filmes paginados (`page`, `size`, `sort`) |
| `GET` | `/filmes/{id}` | Busca um filme pelo ID |
| `GET` | `/filmes/top?limite=5` | Ranking dos filmes com maior média de notas |
| `POST` | `/filmes` | Cadastra um novo filme (`201 Created` + header `Location`) |
| `PUT` | `/filmes/{id}` | Atualiza os dados de um filme |
| `DELETE` | `/filmes/{id}` | Remove um filme (`204 No Content`) |

**Gêneros aceitos (`Genero`):** `ACAO`, `COMEDIA`, `DRAMA`, `TERROR`, `FICCAO_CIENTIFICA`, `ROMANCE`, `ANIMACAO`.

### Avaliações (`/filmes/{id}/avaliacoes`)

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/filmes/{id}/avaliacoes` | Lista as avaliações de um filme |
| `POST` | `/filmes/{id}/avaliacoes` | Registra uma avaliação (`nota` de 1 a 5 e `comentario` opcional) |

---

## 🧪 Testes

Para rodar a suíte de testes:

```bash
./mvnw test
```

Os testes de service (JUnit 5 + Mockito) e de controller (`@WebMvcTest` + MockMvc) **não dependem do banco de dados**.

---

## 📁 Estrutura do repositório

```text
.
├── doc/                         # Documentação do desafio e relatório de avaliação
│   ├── desafio-mentor.md
│   └── relatorio-avaliacao.md
├── o-que-assistir-hoje/         # Aplicação Spring Boot, Docker Compose e migrations
│   ├── src/main/
│   ├── src/test/
│   ├── docker-compose.yml
│   ├── .env.example
│   └── pom.xml
└── README.md
```
