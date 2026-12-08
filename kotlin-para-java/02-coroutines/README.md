# 02 - Coroutines: de CompletableFuture e virtual threads para suspend e Flow

| Arquivo | Assunto | Equivalente Java |
|---|---|---|
| `Servicos.kt` | "APIs remotas" falsas com `delay` | chamadas HTTP |
| `B01_Basico.kt` | `suspend`, `launch`, `async/await`, `coroutineScope`, 100 mil coroutines | `CompletableFuture.supplyAsync`, `allOf` |
| `B02_CancelamentoEErros.kt` | cancelamento cooperativo, `withTimeout`, retentativa, `supervisorScope`, `NonCancellable` | `cancel(true)`, `orTimeout`, `completeOnTimeout` |
| `B03_Dispatchers.kt` | `Dispatchers.IO/Default`, dispatcher sobre **virtual threads**, `limitedParallelism`, ponte `await()`/`future {}` | executores, `newVirtualThreadPerTaskExecutor` |
| `B04_Flow.kt` | Flow frio, operadores, `flowOn`, `retry/catch`, `StateFlow`, `SharedFlow` | Reactor `Flux`, `Sinks` |
| `B05_Channels.kt` | produtor/consumidor, fan-out, `Mutex`, `Semaphore` | `BlockingQueue`, `synchronized`, `Semaphore` |
| `src/main/java/.../ComparacaoJava.java` | o mesmo painel com CompletableFuture e com virtual threads | |

## Coroutines x virtual threads em uma frase

Virtual threads deixam o **código bloqueante barato**; coroutines dão isso **mais** concorrência estruturada estável, cancelamento cooperativo e Flow. Em projeto Kotlin + Spring você usa as duas: coroutines no seu código e, se precisar chamar JDBC/SDK bloqueante, `Dispatchers.IO` ou um dispatcher sobre virtual threads (ver `B03`).

## Testes com tempo virtual

`runTest` (kotlinx-coroutines-test) usa um relógio virtual: `delay(1000)` não espera de verdade, e `currentTime` diz quanto tempo "passou". Os testes provam, por exemplo, que o painel paralelo leva 200ms e o sequencial 450ms, sem deixar a suíte lenta.

## Exercícios (5)

Paralelizar chamadas, timeout com padrão, "primeiro que responder" com `select`, criar um Flow e transformar um Flow. Os testes checam o tempo virtual, então fazer em sequência o que devia ser paralelo reprova.

```bash
./gradlew :02-coroutines:exercicios
./gradlew :02-coroutines:exercicios -Psolucoes
```
