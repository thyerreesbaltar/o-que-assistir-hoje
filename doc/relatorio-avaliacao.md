# 📋 Relatório de Avaliação — "O Que Assistir Hoje?"

> **Data:** 16/12/2026 · **Base:** [desafio-mentor.md](desafio-mentor.md) · **Escopo:** código (`src/main` e `src/test`), migrations, Docker/config, histórico Git (31 commits).
>
> **Como foi feito:** leitura de todo o código-fonte, dos testes e do `git log`. Executei `./mvnw test` (offline, **sem banco no ar**) para validar o critério da Missão 6. **Não** subi a aplicação nem o Docker, então os critérios de aceite que dependem de runtime (Missões 1 a 5) foram avaliados por leitura de código e estão marcados como "não executado".

---

## 1. Resumo executivo

O projeto está **bem acima do esperado para o nível indicado no diagnóstico**. Você entregou as 6 missões **e** três bônus (paginação, Swagger/OpenAPI, validação customizada). A arquitetura em camadas está limpa, a injeção é por construtor, há DTOs de entrada/saída, Flyway com `ddl-auto=validate`, `@RestControllerAdvice` e 27 testes verdes.

Os problemas estão em **detalhes que viram bugs reais** (CORS apontando para `/series/**`, `titulo` vazio aceito, coluna `VARCHAR(100)` vs. limite de 150 no DTO, `contextLoads` quebrando sem banco) e em **boas práticas de acabamento** (nomes, handler genérico demais, mensagens de commit).

| Missão | Resultado | Observação curta |
|---|---|---|
| 1 — Fundação | ✅ Concluída | Seed sem filmes de `TERROR`/`COMEDIA`/`ROMANCE` |
| 2 — Filtros e HTTP | ✅ Concluída | Lista vazia retorna 404; `/filmes` exige `genero` |
| 3 — CRUD + validação | ⚠️ Quase | Validações divergem da especificação e do banco |
| 4 — Erros globais | ⚠️ Quase | JSON diverge do modelo; handler `Exception`/`IllegalArgumentException` amplos demais |
| 5 — Avaliações | ⚠️ Quase | Funciona, mas `404` para "sem avaliações" e `ManyToOne` EAGER |
| 6 — Testes | ⚠️ Parcial | **Critério de aceite falha** (`contextLoads` precisa do banco) |
| Bônus | ✅ 3 de 6 | Paginação, Swagger, validador custom |

**Nota geral estimada: 8,0 / 10** (funcionalidade 9, boas práticas 7,5, testes 7, Git 7).

---

## 2. Resultado do `./mvnw test` (sem banco)

```
Tests run: 28, Failures: 0, Errors: 1
  ✅ AvaliacaoServiceTest      3/3
  ✅ FilmeServiceTest         11/11
  ✅ AvaliacaoControllerTest   4/4
  ✅ FilmeControllerTest       9/9
  ❌ OQueAssistirHojeApplicationTests.contextLoads
     → Connection to localhost:5433 refused (Flyway tenta conectar)
BUILD FAILURE
```

> [!WARNING]
> O critério de aceite da Missão 6 diz: *"`./mvnw test` passa **sem o banco de dados estar rodando**"*. Hoje ele **não passa**. O mentor já avisou disso no item 7 do code review ("o `contextLoads()` também depende do banco estar no ar") e o problema se repetiu.
>
> **Correções possíveis:** apagar o `contextLoads` (os `@WebMvcTest` já cobrem o web layer); ou trocá-lo por um teste com Testcontainers (bônus); ou anotá-lo com `@Disabled`/`@Tag("integration")` e excluí-lo do `surefire` padrão.

---

## 3. Avaliação por missão

### 🟢 Missão 1 — Fundação · ✅

**O que está certo**
- `@GeneratedValue(IDENTITY)` + `BIGSERIAL` coerentes.
- `@Enumerated(EnumType.STRING)` + `CHECK` no banco: o enum fica legível e seguro contra reordenação.
- Migrations V1/V2 (+V3 de renomeio), `ddl-auto=validate`, `open-in-view=false` (ótima escolha).
- Docker Compose: `healthcheck` com `$${DB_USER}`/`$${DB_NAME}` (a pergunta do mentor foi respondida corretamente), `depends_on: service_healthy`, `.env` ignorado e **não** versionado, `.env.example` consistente com `application.properties`.

**Pontos de melhoria**
1. **Seed incompleto para os critérios de aceite:** os 12 filmes só usam `DRAMA`, `ACAO`, `FICCAO_CIENTIFICA` e `ANIMACAO`. Não há `TERROR`, `COMEDIA` nem `ROMANCE`, então `GET /filmes/sorteio?genero=COMEDIA&duracaoMaxima=100` (exemplo do enunciado) **sempre dará 404**. Além disso, *O Auto da Compadecida* está como `ACAO`; deveria ser `COMEDIA`. Corrija via nova migration (`V5__...`), **nunca editando a V2 já aplicada**.
2. **`titulo VARCHAR(100)` vs. DTO com `max = 150`:** um título de 101 a 150 caracteres passa na validação e estoura no banco (`DataIntegrityViolation` → 500). Crie uma migration `ALTER COLUMN titulo TYPE VARCHAR(150)`.
3. A V1 criou colunas em camelCase (`anoLancamento`), corrigido depois na V3. Funciona, mas mostra que o schema deve ser planejado em `snake_case` desde o início. A V3 foi a decisão correta (não reescrever migration aplicada).
4. `docker-compose.yml`: a chave `version: '3.8'` é obsoleta (o Compose v2 emite *warning*); o arquivo não termina com quebra de linha; `SPRING_JPA_HIBERNATE_DDL_AUTO=validate` é redundante (já está no `.properties`).
5. Seeds usam `https://exemplo.com/...`, e os posters não existem. Para um front-end real, use URLs reais ou um placeholder.

### 🟡 Missão 2 — Filtros e respostas HTTP · ✅

**O que está certo**
- Sorteio com filtros opcionais, `findById` com `Optional`, derived query `findByGenero`, 404 em vez de 500.
- Sua resposta à pergunta reflexiva é válida (manutenibilidade). Contraponto para discutir com o mentor: são 4 métodos quase idênticos; com **Specifications** / `Example` ou uma query com `(:genero IS NULL OR f.genero = :genero)` você teria **um** método. Os dois caminhos são aceitáveis, mas vale conhecer o trade-off.

**Pontos de melhoria**
1. **Nomes que mentem** (exatamente o item 6 do code review do desafio): `buscarTodosFilmes()` retorna **um** filme aleatório; `buscarFilmesSorteadoPor...` retorna um só (use `buscarFilmeSorteado...`).
2. **Query duplicada:** `buscarFilmePorId` (`@Query`) repete o `findById` que já existe. Em `alterarFilme` você faz `existsById` + `buscarFilmePorId` + `save` = 3 idas ao banco. Use `findById(id).orElseThrow(...)`; dentro de `@Transactional` o `save` é desnecessário (dirty checking).
3. **`GET /filmes?genero=` exige o parâmetro** (`@RequestParam String genero`). `GET /filmes` sem filtro retorna 400, e a listagem paginada ficou em outra rota (`/filmes/todos`). O bônus pedia `GET /filmes?page=0&size=10&sort=titulo`. Unifique: `GET /filmes?genero=` (opcional) + `Pageable`.
4. **Lista vazia ≠ erro.** `GET /filmes?genero=TERROR` sem resultados deveria ser `200 []`; 404 é para recurso **singular** inexistente (`/filmes/{id}`, sorteio sem resultado).
5. **Parâmetro `genero` como `String` + `Genero.valueOf`:** é case-sensitive (`terror` → 400) e depende de `IllegalArgumentException`. Declare `@RequestParam Genero genero` e o Spring converte (e trate `MethodArgumentTypeMismatchException` no handler). Isso também elimina a duplicação de `valueOf` no service.
6. `Collectors.toList()` pode virar `.toList()` (Java 17).
7. Sorteio com `ORDER BY RANDOM()` é O(n); ótimo para estudo, mas anote o limite em tabelas grandes.

### 🟠 Missão 3 — CRUD com validação · ⚠️

**O que está certo**
- DTOs separados (`CadastroFilmeDTO` / `FilmeDTO`), `FilmeDTO.from(...)` centraliza a conversão, `201 + Location`, `204`, `@Valid`.
- Criar uma constraint própria (`@DataEntre` + `DataEntreValidator`) mostra domínio de Bean Validation: ponto alto.

**Divergências em relação à especificação**

| Regra do enunciado | Seu código | Problema |
|---|---|---|
| `titulo` obrigatório, máx. 150 | `@NotNull @Length(max=150)` | `""` e `"   "` passam. Use `@NotBlank @Size(max=150)`. O exemplo do próprio enunciado envia `"titulo": ""`. |
| `anoLancamento` 1888..ano atual | `@DataEntre(min=1888)` | `null` é aceito (`return true`), mas a coluna é `NOT NULL` → 500. Acrescente `@NotNull`. |
| `duracaoMinutos` positivo | `@Min(0)` | Aceita `0` e `null`. Use `@NotNull @Positive`. |
| `poster` URL válida, **opcional** | `@NotNull @NotBlank @URL(protocol="https", regexp=...)` | Ficou **obrigatório**; e `NOT NULL` na V1. Além disso, `protocol="https"` contradiz a regex que aceita `https?`. Escolha uma regra. |

**Qualidade do código**
1. `@DataEntre` usa o **número mágico `123456789`** como "ano atual" e o `GlobalExceptionHandler` faz `mensagem.replaceAll("123456789", ano)` só para esse campo. É um acoplamento frágil: o handler conhece uma regra de um campo. Alternativas: constante nomeada (`ANO_ATUAL = -1`) com a mensagem montada no próprio validator (`context.buildConstraintViolationWithTemplate(...)`), ou `@Min(1888)` + uma anotação `@AnoNaoFuturo`. Remova também o código comentado (`// private Static final ...`) e o `import Year` sem uso na annotation.
2. `@Length` é do Hibernate Validator (depreciado); prefira `jakarta.validation.constraints.Size`. `@NotNull @NotBlank` é redundante (`@NotBlank` já cobre).
3. **Controller não tão magro:** `postFilme` recebe `Filme` (entidade) do service e converte para DTO no controller, enquanto `putFilme` recebe DTO. Padronize: **o service devolve DTO** (e o controller não importa `model.Filme`). O mesmo vale para `AvaliacaoController`.
4. **`FilmeDTO` não tem `id`**: o cliente só descobre o id pelo `Location`. Inclua `Long id` (e `AvaliacaoDTO`).
5. `Filme.alterarFilme(CadastroFilmeDTO)` faz a **entidade depender do DTO** (camada de modelo importando `dto`). Prefira `filme.atualizar(titulo, ano, ...)` com tipos primitivos/value objects. Além disso há 6 *setters* públicos não usados que furam o encapsulamento; remova-os.
6. `DELETE` com `@Modifying @Query` ignora cascade/callbacks e **não trata filmes com avaliações**: a FK `fk_avaliacao_filme` gera `DataIntegrityViolationException` → cai no `Exception` genérico = **500**. Trate como `409 Conflict` (ou use `ON DELETE CASCADE`, conforme a regra de negócio). `deleteById` + `existsById` é mais idiomático.
7. Faltam `404` na documentação Swagger de `PUT` e `DELETE`.

### 🔴 Missão 4 — Tratamento global de erros · ⚠️

**O que está certo**
- `@RestControllerAdvice`, exceção customizada (`RecursoNaoEncontradosException`, generalizada para filmes e avaliações), `MethodArgumentNotValidException` com lista de campos, enum inválido com mensagem amigável (incluindo os valores aceitos, ótimo detalhe), controllers sem `if null`/`try-catch`.

**Divergências e riscos**
1. **Formato do JSON:** o enunciado pede `"status": 400` e `"timestamp"`. O `ErrorDTO` usa `HttpStatus` (enum), que o Jackson serializa como `"BAD_REQUEST"`, e o campo se chama `timeStamp`. Confirme com um `GET` real e ajuste para `int status` e `timestamp`.
2. **`@ExceptionHandler(Exception.class)` sem log:** você engole o stack trace. Em produção, erro 500 sem `log.error(..., ex)` é impossível de diagnosticar. Adicione `Logger`.
3. **`@ExceptionHandler(IllegalArgumentException.class)` é amplo demais:** *qualquer* `IllegalArgumentException` do sistema (inclusive bugs ou libs) vira "O parâmetro do gênero informado na URL não existe". O comentário no código justifica a escolha, mas o ideal é eliminar a causa (item 5 da Missão 2: usar `Genero` como tipo do `@RequestParam`) e tratar `MethodArgumentTypeMismatchException`.
4. **Rotas inexistentes e métodos não suportados viram 500:** com o handler de `Exception`, `NoResourceFoundException` (404) e `HttpRequestMethodNotSupportedException` (405) acabam como `500 Erro no servidor`. O mesmo vale para `GET /filmes/abc` (`MethodArgumentTypeMismatchException`). Estenda `ResponseEntityExceptionHandler` ou adicione handlers específicos.
5. **A exceção conhece HTTP e DTOs:** `RecursoNaoEncontradosException` recebe `HttpStatus` e `List<DetalheErroDTO>` e tem `toError()`. Camada de domínio/service acoplada à camada web. Prefira uma exceção simples (`new RecursoNaoEncontradoException("Filme", id)`) e deixe **o handler** montar o `ErrorDTO` e o status. O construtor também fixa a mensagem "Filme(s) não foram encontrado(s)!" mesmo para avaliações.
6. Nome no plural (`RecursoNaoEncontrados`) → `RecursoNaoEncontradoException`. O campo `detalheFilmeNãoEncontrado` tem **acento no identificador** (`ã`); evite caracteres não ASCII em código. O `"Não encontrado"` e a mensagem se repetem 7 vezes no service: use uma fábrica/constante.
7. O handler está no pacote `controller`; o convencional é `exception` (ou `handler`/`advice`).
8. `HttpMessageNotReadableException` perde o caso "JSON malformado" com campo `null` no detalhe (ok), mas `ife.getValue()` é concatenado na mensagem sem sanitizar. Em geral é seguro aqui, mas mantenha atenção ao refletir entrada do usuário.

### 🟣 Missão 5 — Relacionamentos e avaliações · ⚠️

**O que está certo**
- `@OneToMany(mappedBy)` + `@ManyToOne`, migration `V4__cria_tabela_avaliacoes.sql` com FK, `dataCriacao` preenchida pelo servidor, DTO de entrada `CadastroAvaliacaoDTO` (`@Min(1) @Max(5) @NotNull`), ranking com `AVG`/`COUNT`/`GROUP BY` em **uma única query**.

**Pontos de melhoria**
1. **`@ManyToOne` sem `fetch = LAZY`:** o padrão é `EAGER`, que é justamente a fonte clássica de N+1. Use `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "filme_id", nullable = false)`.
2. **Coleção com nome no singular** (`Set<Avaliacao> avaliacao`) → `avaliacoes`; a query `JOIN f.avaliacao a` também precisa mudar.
3. **Ranking sem `SELECT new ...`:** a query devolve colunas soltas para `List<RankingFilmeDTO>`. Se funciona na sua versão do Spring Data, é por conversão implícita (`ReturnedType`); a forma explícita e portável é `SELECT new ...dto.RankingFilmeDTO(f.titulo, AVG(a.nota), COUNT(a.id))`. Não executei a aplicação, então confirme com `GET /filmes/top`.
4. **`limite` sem validação:** `?limite=-1` ou `?limite=999999` vão direto à query. Use `@Validated` na classe + `@Min(1) @Max(100)`.
5. **Semântica HTTP:** `GET /filmes/{id}/avaliacoes` devolve **404 quando o filme existe mas não tem avaliações**. Deve ser `200 []`; 404 só se o **filme** não existir. O método `buscarAvalicoesFilme` (typo: "Avalicoes") mistura os dois cenários com uma variável `mensagem` mutável, o que torna o fluxo difícil de ler: separe `if (!existsById) throw`; `return ...stream().map(...).toList()`.
6. **`Location` do POST de avaliação** aponta para `/filmes/{id}/avaliacoes/{idAvaliacao}`, rota que **não existe**. Ou crie o `GET`, ou use `Location` do filme.
7. **DTO:** `AvaliacaoDTO` expõe `dateTime`; o modelo do desafio chama `dataCriacao`. `CadastroAvaliacaoDTO.from(Avaliacao)` não é usado (código morto; DTO de entrada não deveria conhecer a entidade).
8. **Data de criação:** `setDataCriacao(LocalDateTime.now())` no service funciona, mas o padrão é `@PrePersist` ou `@CreationTimestamp` na entidade, retirando o setter público. Considere também `DEFAULT now()` na coluna.
9. **Banco:** adicione `CHECK (nota BETWEEN 1 AND 5)` e um índice em `avaliacao(filme_id)`. A restrição só existe na camada de API.
10. **N+1:** `spring.jpa.show-sql` está comentado e nenhum endpoint lista filmes com avaliações, então não há evidência de que você observou o problema (o desafio pedia essa investigação). Registre no diário o que viu e quando `JOIN FETCH` é necessário.
11. `docs/diario.md` (regra 4 do mentor) **não existe** no repositório.

### ⚫ Missão 6 — Testes · ⚠️

**O que está certo**
- JUnit 5 + Mockito sem subir o Spring nos testes de service (`@ExtendWith(MockitoExtension.class)`), `@WebMvcTest` + `MockMvc` + `@MockitoBean`/mock nos controllers, `@DisplayName` em vários testes, métodos auxiliares de asserção para evitar repetição, `verify(..., never())` no cenário de 400. Cobertura boa: service e controller de filmes e avaliações (27 testes verdes).

**Pontos de melhoria**
1. ❌ **Critério de aceite não atendido** (ver seção 2): `contextLoads` falha sem banco.
2. **Nomenclatura/padrão:** o desafio pediu nomes como `deveRetornar404QuandoFilmeNaoExistir()` e **Given/When/Then**. Os métodos seguem `testXxx` e não há marcação de AAA/GWT. Os que já seguem a ideia (`testRetornar404QuandoNãoExistirFilme`) usam acento no identificador.
3. **O teste do 404 não valida o corpo:** o enunciado pede "404 com o JSON de erro padronizado". Falta `jsonPath("$.status")`, `$.erro`, `$.detalhes[0].mensagem`. É exatamente o teste que protegeria o formato do item 1 da Missão 4.
4. **`POST /filmes` válido não verifica o header `Location`** (`header().string("Location", ...)`), item explícito do enunciado.
5. **Dados inválidos nos testes:** `AvaliacaoServiceTest` usa `nota = 10` (a regra é 1..5). Passa porque tudo é mock, mas ensina um dado errado.
6. **`AvaliacaoServiceTest` declara `@InjectMocks FilmeService filmeService` sem usar**; e `cadastrarAvaliacao(1L, null)` passa `null` como DTO.
7. **Comentários de rascunho** deixados: `// Corrigir`, `// CHECAR ESSE TESTE`. Resolva ou remova antes de entregar.
8. **Cenários sem teste:** validação de cada regra do `CadastroFilmeDTO` (título vazio, ano 1500, duração 0, poster inválido); `PUT`/`DELETE` com 404; `GlobalExceptionHandler` para enum inválido; `/filmes/top`, caso `limite` inválido.
9. O pom declara `junit-jupiter-api` e `mockito-core` **manualmente** (item 7 do code review do desafio). Já vêm transitivamente dos starters de teste. Remova também `flyway-core` (o `spring-boot-starter-flyway` já o traz) e confira se `spring-boot-starter-data-jpa-test` é necessário (você não tem `@DataJpaTest`).

---

## 4. Bônus entregues

| Bônus | Status | Comentário |
|---|---|---|
| Paginação | ✅ | `Pageable` + `@PageableDefault` + `serialization-mode=via-dto` (ótimo: evita o *warning* de serialização de `PageImpl`). Falta unificar com `GET /filmes`. |
| Swagger / OpenAPI | ⚠️ | Anotações completas e úteis. **Risco:** `springdoc-openapi-starter-webmvc-ui:2.8.5` está **fixado** e o projeto usa Spring Boot `4.2.0` (starters `webmvc`/`flyway` novos). A linha 2.8.x foi feita para Boot 3.x; verifique `http://localhost:8080/swagger-ui.html` e use a versão 3.x do springdoc compatível com Boot 4. O comentário "Verifique a versão compatível" ficou no pom: confirme e remova. |
| Validador custom | ✅ | `@DataEntre` (ver ressalvas na Missão 3). |
| Profiles, Testcontainers, front-end, Dockerfile de produção | ❌ | Não entregues. **Testcontainers** resolveria o `contextLoads` e permitiria um `@DataJpaTest` real para a query do ranking. |

---

## 5. Configuração, segurança e estrutura

| Item | Avaliação |
|---|---|
| `.env` | ✅ ignorado e não versionado |
| `.env.example` | ✅ consistente com `application.properties` (falta quebra de linha no final) |
| CORS (`WebConfig`) | ❌ **Bug:** `addMapping("/series/**")` é herança do projeto de séries/frases. A API é `/filmes/**`, então **o CORS não está sendo aplicado aos seus endpoints** e um front em outra origem será bloqueado. Troque para `/filmes/**`. Os métodos (`GET, POST, PUT, DELETE`) estão corretos (menor privilégio). |
| `.gitignore` | ⚠️ o `.gitignore` do projeto ignora `.vscode/`, mas `.vscode/settings.json` (raiz do repositório) foi **commitado** no commit `5ae5804`. Rode `git rm --cached .vscode/settings.json` ou, se for intencional, documente. |
| `application.properties` | ⚠️ O comentário sobre `open-in-view` descreve o comportamento de `true`, mas o valor é `false`. Corrija o texto para não confundir. |
| Documentação | ⚠️ O `README.md` tem 1 linha. Documente: pré-requisitos, como criar o `.env`, `docker compose up`, como rodar testes e URL do Swagger. |
| Dockerfile.dev | ✅ adequado para devcontainer. `Dockerfile` de produção multi-stage ficou como bônus. |

---

## 6. Padrões de código e boas práticas (visão geral)

**Pontos fortes:** camadas bem separadas; injeção por construtor; DTOs como `record`; Flyway; `open-in-view=false`; transações em operações de escrita; handler global; testes isolados do banco (exceto `contextLoads`).

**A evoluir:**
- **Nomenclatura:** misture menos verbos (`pegar`, `buscar`, `get`, `post`). Convenção sugerida: controller `listar/buscar/cadastrar/atualizar/remover`; service igual. Corrija typos (`Avalicoes`, `genêro`, `páginação`, `refente`, `avalições`, `intanciados`).
- Parâmetro `FilmeRepository` em maiúscula no construtor de `FilmeService`; variável `dataMAxima`, `avals`, `er`.
- Sem **logs** em nenhuma classe.
- Faltam `@Transactional(readOnly = true)` nas consultas dos services.
- **Anotações do Swagger** ocupam mais espaço que a lógica dos controllers. Considere mover para uma interface `FilmeApi` implementada pelo controller.
- Há `import`s e código comentado a limpar; configure o formatter/Checkstyle e *Organize Imports*.
- Indentação mista (tabs e 4 espaços; alguns arquivos com `CRLF`). Use `.editorconfig` e `.gitattributes` (`* text=auto eol=lf`).

---

## 7. Validação dos commits

### 7.1 Panorama

- 31 commits, autor único, de 20/11 a 16/12/2026, branch única `main`. **A `main` local está 9 commits à frente de `origin/main`** (ainda não publicados); falta o `git push`.
- **A maior parte segue Conventional Commits** (`feat`, `fix`, `docs`, `build`, `chore`, `refactor`, `test`): excelente hábito.
- O histórico **conta a evolução** do projeto nas Missões 1 e 2 (migrations → entidade → busca → CRUD).

### 7.2 Bons exemplos ✅

| Commit | Por quê |
|---|---|
| `d75202e feat: adicionar migration V1 e V2.` | Atômico, tipo correto |
| `b254c2e feat: adicionar classe filme e enum genero.` | Um conceito por commit |
| `a70d787 refactor: alterar nome de coluna na tabela filme.` | Nova migration em vez de reescrever a antiga |
| `2d10e6d refactor: remover class não utilizada.` | Limpeza isolada |
| `5cca607 build: adicionar dependencia flywaydb.` | Dependência com a configuração relacionada |

### 7.3 Problemas encontrados ❌

| Commit | Problema | Sugestão |
|---|---|---|
| `353995a congetional` | Sem tipo, typo, sem significado (`conventional`?) | `docs: adicionar desafio do mentor` |
| `2323dd4 first commit` / `b16e084 Criado projeto Java...` | Sem prefixo de tipo, padrão diferente dos demais | `chore: inicializar projeto Spring Boot` |
| `b20ed82 Alterações gerais.` | **Pior commit do repositório:** 9 arquivos, +275 linhas (entidade `Avaliacao`, controller, service, repository, exceção e refatoração do `FilmeService`) sob mensagem genérica, sem tipo. Também altera a permissão de `mvnw` sem relação. | Dividir em `feat: adicionar entidade Avaliacao`, `feat: adicionar repository/service de avaliação`, `feat: adicionar endpoints de avaliação`, `refactor: ...` |
| `8d89a6a feat: cadastrar, alterar deletar filme, criar exceptions.` | 11 arquivos / 399 linhas misturando CRUD, validador custom, DTOs de erro e handler. Falta vírgula; "criar exceptions" é outro commit. | Um commit por item do checklist (regra 2 do mentor) |
| `b07155e feat: adicionar busca de filme Implementa funcionalidade ...` | **Assunto com ~200 caracteres**, sem separar *subject* e *body*, typo ("completamentealeatorio") | Assunto ≤ 72 caracteres + corpo em linhas separadas (`git commit` sem `-m` único) |
| `e1ec287 fix: Corrigir migrates` | O arquivo é **novo** (`V4__cria_tabela_avaliacoes.sql`); não há nada sendo "corrigido". Tipo errado e verbo vago. | `feat: criar migration da tabela de avaliacoes` |
| `f5190f3 test: Criar testes para os controllers e services` | 4 arquivos / 639 linhas; correto como tipo, mas poderia ser 2 ou 4 commits | `test: ... FilmeService`, `test: ... FilmeController` etc. |
| `8f5742f build: Adicionar dependencia` | Não diz qual (springdoc) | `build: adicionar springdoc-openapi` |
| `38a728e docs: Documentar metodos no controller` | Adiciona Swagger e **também** altera `AvaliacaoRepository`/`AvaliacaoService` (+7 linhas) | Separar a parte de código |
| `d74cf4d feat: ...paginação` | Mistura paginação, 96 linhas de anotações Swagger e propriedade de config | Separar docs de feature |
| `fdc5067 docs: alterar nome do container` | Altera `docker-compose.yml`: o tipo é `chore`/`build`, não `docs` | `chore: renomear container do postgres` |
| `b1865d9 chore: ignorar arquivos .env...` | Também adiciona `.devcontainer/devcontainer.json` (não relacionado) | Commit separado: `chore: adicionar devcontainer` |
| `5ae5804 build: adicionar dependencias de flyway, junit e mockito.` | Inclui `.vscode/settings.json` por engano; e as dependências de junit/mockito eram redundantes | Remover do tracking |
| `bf50b8c`, `fccc5c4` | `docs: :memo:` mistura gitmoji com Conventional Commits | Escolha **um** padrão |

### 7.4 Padrões a uniformizar

1. **Capitalização:** commits antigos em minúsculas (`feat: adicionar...`) e os recentes em maiúscula (`feat: Criar DTOs.`). Escolha um (recomendado: minúscula, sem ponto final).
2. **Ponto final:** use em todos ou em nenhum (convencional: nenhum).
3. **Verbo no imperativo**, consistentemente em PT-BR ("adicionar", "corrigir").
4. **Assunto ≤ 72 caracteres**; detalhes no corpo.
5. **Escopo opcional** ajuda: `feat(avaliacao): ...`, `fix(migration): ...`.
6. **Commits do dia 16/12:** 9 commits em 1 dia com mudanças grandes (Missões 4, 5 e 6 + bônus) indicam acúmulo de trabalho. Prefira commits pequenos ao longo do desenvolvimento, **um por item do checklist**.
7. Os commits `docs: atualizar itens concluídos` do `desafio-mentor.md` estão corretos, mas poderiam acompanhar o commit da feature correspondente.
8. Não há PRs/branches de feature. Para portfólio, crie `feat/missao-5-avaliacoes` e abra PR para a `main` (mesmo sozinho), assim a história fica mais navegável.

> [!TIP]
> Os 9 commits mais recentes **ainda não foram enviados** ao `origin`, então ainda dá para melhorá-los com `git rebase -i` (por exemplo, dividir `b20ed82 Alterações gerais.` e renomear `e1ec287`) antes do `git push`. Os 22 anteriores já estão publicados: **não reescreva**; aplique o padrão daqui para frente.

---

## 8. Plano de ação priorizado

### 🔴 Alta prioridade (bugs / critérios de aceite)
1. Corrigir o `contextLoads` para `./mvnw test` passar **sem banco**.
2. Trocar `/series/**` por `/filmes/**` no `WebConfig` (CORS).
3. Migration `V5`: `titulo VARCHAR(150)`; seeds de `TERROR`, `COMEDIA` e `ROMANCE`; corrigir o gênero de *Auto da Compadecida*.
4. Validações do `CadastroFilmeDTO`: `@NotBlank` no título, `@NotNull` em ano/duração, `@Positive` na duração, decidir se `poster` é opcional.
5. Tratar 404/405/tipo inválido no handler (hoje viram 500) e adicionar **log** no handler genérico.
6. Tratar `DELETE` de filme com avaliações (409 ou cascade).
7. `GET /filmes/{id}/avaliacoes` sem avaliações → `200 []`.

### 🟡 Média prioridade (qualidade)
8. Padronizar JSON de erro (`status` numérico, `timestamp`).
9. Service devolver DTO; `FilmeDTO`/`AvaliacaoDTO` com `id`; renomear `dateTime` → `dataCriacao`.
10. `@RequestParam Genero genero` (tipo enum) e `GET /filmes` unificado com paginação.
11. `@ManyToOne(fetch = LAZY)` + `@JoinColumn`, renomear coleção para `avaliacoes`, `@CreationTimestamp`/`@PrePersist`.
12. Desacoplar a exceção de `HttpStatus`/DTOs; renomear para `RecursoNaoEncontradoException`.
13. Remover dependências redundantes do `pom.xml` e verificar a versão do springdoc com Boot 4.
14. Testes: corpo do 404, `Location`, regras de validação, nomes `deveX...QuandoY`, Given/When/Then.
15. `git rm --cached .vscode/settings.json`; README com instruções de execução; criar `doc/diario.md`.

### 🟢 Baixa prioridade (evolução)
16. Testcontainers + `@DataJpaTest` para queries (ranking, sorteio).
17. Profiles `dev`/`test`; Dockerfile multi-stage de produção.
18. Substituir os 4 métodos de sorteio por Specification/query única (e comparar com a sua decisão).
19. Revisar nomenclatura (verbos, typos, acentos em identificadores) e adicionar `.editorconfig`.
20. Padronizar mensagens de commit (seção 7.4).

---

## 9. Conceitos para estudar a seguir

- **`ResponseEntityExceptionHandler`** e o formato **RFC 9457 `ProblemDetail`** (suporte nativo do Spring 6+).
- **`@Transactional(readOnly = true)`**, *dirty checking* e por que `save()` é desnecessário em entidade gerenciada.
- **`FetchType.LAZY` vs `EAGER`**, `@EntityGraph`, `JOIN FETCH`, `@BatchSize`.
- **Projeções do Spring Data** (interface/record) vs `SELECT new`.
- **Specifications / Query by Example** para filtros dinâmicos.
- **Testcontainers** + `@ServiceConnection` (Spring Boot 3.1+).
- **Conventional Commits** (conventionalcommits.org) e `git rebase -i`.

---

## 10. Conclusão

Ótimo trabalho: entrega completa, arquitetura consistente e boas escolhas técnicas (`open-in-view=false`, enum como `STRING`, Flyway sem reescrever migrations, `serialization-mode=via-dto`). O que separa o projeto de um nível **pleno** são principalmente: **(1)** aderência fiel à especificação (validações, formato do erro, `contextLoads`), **(2)** semântica HTTP/erros robustos (lista vazia, 404/405, 409), **(3)** acabamento (nomes, logs, README, diário) e **(4)** disciplina de commits (um por item, mensagens padronizadas). Corrigindo os itens de alta prioridade, o projeto passa com folga em todos os critérios de aceite.
