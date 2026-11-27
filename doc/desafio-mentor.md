# 🎬 Desafio: "O Que Assistir Hoje?" — API de Recomendação de Filmes

> Desafio elaborado a partir do seu projeto `gerador-frases-aleatorias`.
> Objetivo: consolidar o que você já domina e dar **um passo além**, sem pular etapas.

---

## 1. Diagnóstico do seu nível atual

Analisei o seu back-end e este é o retrato honesto (e positivo!) de onde você está:

### ✅ O que você já domina

| Conceito | Onde aparece no seu código |
|---|---|
| Arquitetura em camadas (Controller → Service → Repository) | `FrasesController`, `FraseService`, `FraseRepository` |
| Injeção de dependência **por construtor** (boa prática!) | `FraseService`, `FrasesController` |
| Mapeamento JPA básico (`@Entity`, `@Table`, `@Id`) | `Frase` |
| Consultas customizadas com JPQL (`@Query`) | `buscarFraseAleatoria()` |
| DTO com `record` para não expor a entidade | `FraseDto` |
| Configuração de CORS para integrar com front-end | `CorsConfiguration` |
| Variáveis de ambiente e `.env` | `application.properties` |
| Docker Compose com PostgreSQL + devcontainer | `docker-compose.yml`, `Dockerfile.dev` |

Isso já é mais do que muita gente faz no primeiro projeto — especialmente o Docker e a injeção por construtor.

### 🔍 Code review: pontos de melhoria (seu "aquecimento")

Antes de começar o desafio novo, resolva estes pontos **no projeto atual**. Cada um ensina algo que você vai usar no desafio.

1. **E se a tabela estiver vazia?** `buscarFraseAleatoria()` retorna `null` e o `FraseService` vai lançar `NullPointerException` → o front recebe um erro 500 genérico.
   - 🎯 Estude: `Optional<T>` no repository e como retornar **404** em vez de 500.
2. **Healthcheck copiado de outro projeto:** no `docker-compose.yml` o healthcheck usa `pg_isready -U postgres -d screensound`. Esse banco não é o seu!
   - 🎯 Use as variáveis `${DB_USER}` e `${DB_NAME}`. (Para pesquisar: qual a diferença entre `${VAR}`, que o Compose resolve, e `$${VAR}`, que é resolvido pelo shell dentro do container?)
3. **CORS permissivo demais:** você libera `TRACE` e `CONNECT`, mas sua API só usa `GET`.
   - 🎯 Princípio do menor privilégio: libere apenas o necessário.
4. **`.env.example` inconsistente:** ele define `DB_URL`, mas o `application.properties` usa `DB_HOST`. Quem clonar o projeto não vai conseguir rodar.
5. **Dados inseridos manualmente via script SQL.** Funciona, mas não é reproduzível.
   - 🎯 Estude **Flyway** (migrations versionadas). Você vai precisar dele no desafio.
6. **Nomes:** `getFrases()` retorna **uma** frase. Nomes que mentem custam caro em times grandes.
7. **Dependências duplicadas no `pom.xml`:** `junit-jupiter-api` e `mockito-core` já vêm nos starters de teste. E... nenhum teste foi escrito ainda 😉. O `contextLoads()` também depende do banco estar no ar.

> [!TIP]
> Faça um commit por item corrigido. Mensagens de commit claras são parte do seu portfólio.

---

## 2. O Desafio

### Contexto

Você foi contratado(a) por uma startup que quer resolver o eterno problema: **"o que eu assisto hoje?"**.
A API deve sortear filmes (como você já fez com as frases), mas agora com **filtros, cadastro, avaliações dos usuários e tratamento de erros profissional**.

### Stack (a mesma que você já usa)

- Java 17 + Spring Boot (mesma versão do seu projeto)
- Spring Data JPA + PostgreSQL (via Docker Compose)
- **Novos:** Bean Validation (`spring-boot-starter-validation`), Flyway, JUnit 5 + Mockito

### Modelo de domínio

```mermaid
erDiagram
    FILME ||--o{ AVALIACAO : "recebe"
    FILME {
        Long id PK
        String titulo
        Integer anoLancamento
        Genero genero
        Integer duracaoMinutos
        String sinopse
        String poster
    }
    AVALIACAO {
        Long id PK
        Integer nota
        String comentario
        LocalDateTime dataCriacao
        Long filme_id FK
    }
```

- `Genero` é um **enum**: `ACAO`, `COMEDIA`, `DRAMA`, `TERROR`, `FICCAO_CIENTIFICA`, `ROMANCE`, `ANIMACAO`.
- Um filme tem **muitas** avaliações; cada avaliação pertence a **um** filme.

---

## 3. Missões (faça em ordem!)

Cada missão adiciona **um conceito novo**. Não avance sem a anterior estar funcionando.

### 🟢 Missão 1 — Fundação (consolidação)

> Conceitos: o que você já sabe + `@GeneratedValue` + `@Enumerated` + Flyway

- [X] Criar o projeto no Spring Initializr com a mesma estrutura de pacotes que você já usa.
- [X] Configurar Docker Compose com PostgreSQL (aproveite o seu, **já corrigido**).
- [X] Criar a entidade `Filme` com ID gerado automaticamente pelo banco.
- [X] Mapear `genero` como enum salvo como **texto** no banco (não como número — pesquise por quê).
- [x] Criar a migration `V1__cria_tabela_filmes.sql` e `V2__insere_filmes_iniciais.sql` com pelo menos 10 filmes.
- [x] Trocar `ddl-auto=update` por `ddl-auto=validate`. (Quem manda no schema agora é o Flyway.)

**Endpoint:**

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/filmes/sorteio` | Retorna um filme aleatório |

✅ **Critério de aceite:** subir a aplicação do zero (`docker compose down -v` + start) e o endpoint já retornar um filme, sem nenhum insert manual.

---

### 🟡 Missão 2 — Filtros e respostas HTTP corretas

> Conceitos: `@RequestParam`, derived queries, `Optional`, `ResponseEntity`

- [X] O sorteio deve aceitar filtros **opcionais**:
  - `GET /filmes/sorteio?genero=TERROR`
  - `GET /filmes/sorteio?duracaoMaxima=120`
  - `GET /filmes/sorteio?genero=COMEDIA&duracaoMaxima=100`
- [X] Se nenhum filme atender ao filtro → **404 Not Found** (nunca 500!).
- [X] Criar `GET /filmes/{id}` → 200 com o filme ou 404.
- [X] Criar `GET /filmes?genero=DRAMA` → lista filtrada usando **derived query** (método do repository sem `@Query`, ex.: `findByGenero`).

✅ **Critério de aceite:**

```http
GET /filmes/sorteio?genero=TERROR&duracaoMaxima=10
→ 404 Not Found
```

> [!NOTE]
> Pergunta para refletir: é melhor ter um único método no repository com todos os filtros ou vários métodos? Anote sua resposta e o motivo — vamos discutir.
  Resposta: No caso acima é melhor ter vários métodos no repository, fazendo a consulta personalizada para cada caso facilitando no momento da manutenção e alterações se necesário.
---

### 🟠 Missão 3 — CRUD com validação

> Conceitos: `@PostMapping`/`@PutMapping`/`@DeleteMapping`, `@RequestBody`, Bean Validation, DTOs de entrada vs. saída

| Método | Rota | Sucesso | Erros |
|---|---|---|---|
| `POST` | `/filmes` | **201 Created** + header `Location` | 400 |
| `PUT` | `/filmes/{id}` | 200 OK | 400, 404 |
| `DELETE` | `/filmes/{id}` | **204 No Content** | 404 |

Regras de validação:

- `titulo`: obrigatório, máx. 150 caracteres
- `anoLancamento`: entre 1888 e o ano atual
- `genero`: obrigatório
- `duracaoMinutos`: positivo
- `poster`: deve ser uma URL válida (opcional)

- [ ] Criar **DTOs separados**: `CadastroFilmeDto` (entrada) e `FilmeDto` (saída). Por que não usar o mesmo? Pesquise sobre *mass assignment*.
- [ ] Mover a conversão Entidade ↔ DTO para um lugar só (ex.: método estático `FilmeDto.from(filme)` ou construtor na entidade).

✅ **Critério de aceite:**

```http
POST /filmes
Content-Type: application/json

{ "titulo": "", "anoLancamento": 1500, "genero": null }

→ 400 Bad Request
```

---

### 🔴 Missão 4 — Tratamento global de erros

> Conceitos: exceções customizadas, `@RestControllerAdvice`, `@ExceptionHandler`

Hoje cada erro sai com um formato diferente. Padronize **todas** as respostas de erro:

```json
{
  "status": 400,
  "erro": "Dados inválidos",
  "detalhes": [
    { "campo": "titulo", "mensagem": "não deve estar em branco" },
    { "campo": "anoLancamento", "mensagem": "deve ser maior ou igual a 1888" }
  ],
  "timestamp": "2026-11-20T19:52:28"
}
```

- [ ] Criar `FilmeNaoEncontradoException` e lançá-la no service.
- [ ] Criar uma classe `@RestControllerAdvice` que trate:
  - `FilmeNaoEncontradoException` → 404
  - `MethodArgumentNotValidException` → 400 com a lista de campos
  - Enum inválido (`?genero=BANANA`) → 400 com mensagem amigável
- [ ] Remover qualquer `if (x == null)` / `try/catch` de controller. O controller deve ficar **magro**.

---

### 🟣 Missão 5 — Relacionamentos e avaliações

> Conceitos: `@OneToMany` / `@ManyToOne`, JPQL com agregação, problema N+1

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/filmes/{id}/avaliacoes` | Avalia um filme (nota de 1 a 5 + comentário opcional) |
| `GET` | `/filmes/{id}/avaliacoes` | Lista as avaliações do filme |
| `GET` | `/filmes/top?limite=5` | Ranking dos filmes com **maior média** de notas |

- [ ] `dataCriacao` deve ser preenchida automaticamente (não vem do cliente).
- [ ] O ranking deve vir de uma **única** query JPQL usando `AVG` e `GROUP BY`, retornando um DTO como:
  ```json
  { "titulo": "Interestelar", "media": 4.7, "totalAvaliacoes": 12 }
  ```
- [ ] Ative `spring.jpa.show-sql=true` e observe quantas queries são executadas ao listar filmes com avaliações. Pesquise sobre **N+1** e `JOIN FETCH`.
- [ ] Migration `V3__cria_tabela_avaliacoes.sql`.

> [!WARNING]
> Cuidado ao retornar a entidade `Filme` diretamente com a lista de avaliações: você pode cair em **recursão infinita no JSON** ou `LazyInitializationException`. Mais um motivo para usar DTOs.

---

### ⚫ Missão 6 — Testes automatizados

> Conceitos: testes unitários com Mockito, testes de controller com MockMvc

- [ ] **Testes unitários do `FilmeService`** (JUnit 5 + Mockito, sem subir o Spring):
  - sorteio retorna o filme quando o repository encontra
  - sorteio lança `FilmeNaoEncontradoException` quando o repository retorna vazio
  - cadastro salva e retorna o DTO correto
- [ ] **Testes do controller** com `@WebMvcTest` + `MockMvc`:
  - `GET /filmes/{id}` inexistente → 404 com o JSON de erro padronizado
  - `POST /filmes` inválido → 400
  - `POST /filmes` válido → 201 com header `Location`
- [ ] Use o padrão **Given / When / Then** (ou Arrange / Act / Assert) e nomes descritivos:
  `deveRetornar404QuandoFilmeNaoExistir()`

✅ **Critério de aceite:** `./mvnw test` passa **sem o banco de dados estar rodando**.

---

## 4. 🏆 Bônus (para quem quiser ir além)

- **Paginação:** `GET /filmes?page=0&size=10&sort=titulo` usando `Pageable`.
- **Documentação:** adicione SpringDoc OpenAPI e acesse o Swagger UI.
- **Profiles:** `application-dev.properties` e `application-test.properties`.
- **Testcontainers:** teste o repository contra um PostgreSQL real em container.
- **Front-end:** adapte o front do desafio das frases para sortear filmes com um `<select>` de gênero.
- **Dockerfile de produção** com *multi-stage build* (diferente do seu `Dockerfile.dev`).

---

## 5. Regras do mentor 🧭

1. **Não copie soluções prontas.** Use a documentação oficial (Spring, Hibernate, Flyway) antes de recorrer a tutoriais.
2. **Um commit por item do checklist.** Ao final, seu histórico conta a história da sua evolução.
3. **Teste cada endpoint** (Postman, Insomnia, HTTPie ou um arquivo `.http` no VS Code) antes de marcar como concluído.
4. **Anote suas dúvidas** em um `docs/diario.md`. Dúvida registrada é dúvida que vira aprendizado.
5. Ao terminar cada missão, me peça um **code review** — vou analisar como faria com um dev do meu time.

---

## 6. Checklist de conceitos que você vai praticar

| Conceito | Missão |
|---|---|
| `@GeneratedValue`, `@Enumerated` | 1 |
| Flyway (migrations) | 1, 5 |
| `@RequestParam`, `@PathVariable` | 2 |
| Derived queries | 2 |
| `Optional` e `ResponseEntity` | 2 |
| Códigos HTTP corretos (200, 201, 204, 400, 404) | 2, 3 |
| Bean Validation | 3 |
| DTOs de entrada vs. saída | 3 |
| Exceções customizadas + `@RestControllerAdvice` | 4 |
| `@OneToMany` / `@ManyToOne` | 5 |
| JPQL com agregação e projeção em DTO | 5 |
| Problema N+1 e `JOIN FETCH` | 5 |
| JUnit 5 + Mockito | 6 |
| `@WebMvcTest` + MockMvc | 6 |

Bons estudos! 🚀
