# 05 - Spring WebFlux + R2DBC com coroutines

A mesma ideia de biblioteca, agora reativa de ponta a ponta (Netty + R2DBC), mas escrita **sem Mono/Flux**: `suspend fun` e `Flow`.

| Java (Reactor) | Kotlin (coroutines) |
|---|---|
| `Mono<Livro> buscar(Long id)` | `suspend fun buscar(id: Long): Livro` |
| `Flux<Livro> listar()` | `fun listar(): Flow<Livro>` |
| `Mono<Void> remover(...)` | `suspend fun remover(...)` |
| `ReactiveCrudRepository<Livro, Long>` | `CoroutineCrudRepository<Livro, Long>` |
| `.switchIfEmpty(Mono.error(...))` | `?: throw ...` |
| `Mono.zip(a, b, c).map(t -> ... t.getT1() ...)` | `coroutineScope { async {...} }` com nomes |
| `RouterFunctions.route()...` | `coRouter { GET("/x") { ... } }` |
| `Sinks.many().multicast()` + SSE | `MutableSharedFlow` + `produces = TEXT_EVENT_STREAM` |
| `StepVerifier.create(...)` | `runTest { }` + MockK `coEvery` |

## Arquivos

- `Livro.kt`: entidade R2DBC como **data class** (sem JPA, sem proxy), DTO validado e repositório com `Flow` e `suspend`
- `LivroService.kt`: CRUD suspend, `estatisticas()` com 3 consultas em paralelo, `SharedFlow` de novidades
- `LivroController.kt`: controller anotado com `suspend` e `Flow`, SSE em `/livros/novidades`
- `Rotas.kt`: as mesmas consultas pela DSL funcional `coRouter` em `/v2/livros`

## Rodar

```bash
docker compose up -d                     # na raiz (Postgres na 5433)
./gradlew :05-webflux-coroutines:bootRun # porta 8082
curl -N localhost:8082/livros/novidades  # deixe aberto e crie um livro pelo requests.http
```

O schema e os dados iniciais vêm de `schema.sql`/`data.sql` (`spring.sql.init.mode=always`), já que o Flyway não fala R2DBC.

## Testes (9)

- `LivroControllerTest`: `@WebFluxTest` + `@MockkBean` + `coEvery`, incluindo a rota `coRouter`
- `LivroServiceTest`: `runTest` prova que as estatísticas levam 100ms virtuais (paralelo) e não 400ms
- `ReativoIntegrationTest`: Netty em porta aleatória + R2DBC + Postgres 18 no Testcontainers

## Para praticar

1. Adicione `GET /livros/buscar?q=` que combina título e autor usando `merge` de dois Flows.
2. Chame uma API externa com `WebClient` e `awaitBody<T>()` (ex.: buscar capa por ISBN) com `withTimeoutOrNull`.
3. Faça o SSE de novidades mandar um "heartbeat" a cada 15 s combinando dois Flows.
