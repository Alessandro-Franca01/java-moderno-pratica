# Java Moderno: revisão do 8 ao 22

Resumão das features que mudaram o jeito de escrever Java, versão por versão, com um exemplo curto de cada e alguns conceitos avançados no fim. Não é referência completa: é o que vale relembrar.

O projeto [`referencia/`](../referencia) tem um exemplo executável de tudo o que aparece aqui, com 38 testes que provam o comportamento.

```bash
cd referencia
# JDK 22 ou mais novo (testado no 25) + Maven 3.9+
mvn test                       # 38 testes
mvn -q compile exec:java       # roda todas as demos em ordem
mvn -q compile exec:java -Dexec.mainClass=com.estudo.java.java21.Java18a21   # uma só
```

| Pacote | Versões | Destaques |
|---|---|---|
| `java08` | **8 LTS** | lambdas, streams, Optional, java.time, default methods, CompletableFuture |
| `java11` | 9, 10, **11 LTS** | List.of, var, HttpClient, String.lines/strip/repeat |
| `java17` | 12 a **17 LTS** | switch expression, text block, record, instanceof com pattern, sealed |
| `java21` | 18 a **21 LTS** | switch com pattern, record patterns, sequenced collections, virtual threads |
| `java22` | 22 | `_` sem nome, FFM API (chamar C sem JNI) |
| `avancado` | — | generics (PECS, bounds, type token), concorrência moderna |

Ciclo de lançamento: desde o 9, sai uma versão a cada 6 meses (março e setembro). A cada 2 anos uma é **LTS** (8, 11, 17, 21, 25). Em produção, quase todo mundo pula de LTS em LTS.

---

## Java 8 (LTS, 2014): a virada funcional

**Lambdas e interfaces funcionais.** Qualquer interface com um único método abstrato aceita lambda. As que mais aparecem: `Function<T,R>`, `Predicate<T>`, `Supplier<T>`, `Consumer<T>`, `BiFunction`, `UnaryOperator`.

```java
Predicate<Pedido> caro = p -> p.valor() >= 500;
Function<Pedido, String> cliente = Pedido::cliente;        // method reference
pedidos.stream().filter(caro).map(cliente.andThen(String::toUpperCase))...
```

Os 4 tipos de method reference: estático (`Integer::parseInt`), de instância de um objeto (`System.out::println`), de instância de "qualquer objeto" do tipo (`String::length`) e construtor (`ArrayList::new`).

**Default e static methods em interface.** Interfaces ganharam comportamento sem quebrar quem já as implementava (foi assim que `Collection` ganhou `stream()`).

**Streams.** Pipeline preguiçoso: nada roda até a operação terminal.

```java
Map<String, Double> porCategoria = pedidos.stream()
    .collect(groupingBy(Pedido::categoria, summingDouble(Pedido::valor)));   // GROUP BY + SUM

Map<Boolean, Long> acima = pedidos.stream().collect(partitioningBy(p -> p.valor() > 200, counting()));
Map<String, Double> maior = pedidos.stream().collect(toMap(Pedido::cliente, Pedido::valor, Math::max));
```

Pontos que caem em entrevista: `toMap` sem função de merge lança exceção em chave repetida; `parallelStream` usa o ForkJoinPool comum e raramente compensa em código de servidor; stream não pode ser reutilizado; evite efeitos colaterais dentro de `map`.

**Optional.** Para **retorno** de método que pode não ter valor. Não use como campo, parâmetro ou em coleção. Prefira `map`/`orElse`/`orElseThrow` a `isPresent()` + `get()`.

**java.time.** Imutável e thread-safe. `LocalDate`/`LocalDateTime` (sem fuso), `ZonedDateTime` (com fuso), `Instant` (ponto na linha do tempo, UTC), `Period` (anos/meses/dias), `Duration` (horas/segundos). No banco e na API, trafegue `Instant` ou `OffsetDateTime`.

**CompletableFuture.** Composição assíncrona: `supplyAsync`, `thenApply`, `thenCompose` (flatMap), `thenCombine` (junta dois), `exceptionally`/`handle`.

Também do 8: Metaspace no lugar do PermGen, `StringJoiner`/`String.join`, `Base64`, anotações repetíveis.

## Java 9 e 10

- **Módulos (JPMS, 9):** `module-info.java` com `requires`/`exports`. Encapsulamento forte do próprio JDK. Em aplicação comum quase ninguém usa, mas é o motivo de erros "illegal reflective access" em libs antigas.
- **Fábricas imutáveis (9):** `List.of`, `Set.of`, `Map.of`, `Map.entry`. Não aceitam `null`, e alterar lança `UnsupportedOperationException`. `List.copyOf` (10) copia para imutável.
- **Streams (9):** `takeWhile`/`dropWhile` (param no primeiro que falha, diferente de `filter`), `Stream.iterate(seed, condição, próximo)`, `Stream.ofNullable`.
- **Optional (9):** `or`, `ifPresentOrElse`, `stream()`.
- **Métodos `private` em interface (9).**
- **JShell (9):** REPL do Java. Ótimo para testar uma API rapidinho.
- **G1 vira o GC padrão (9).**
- **`var` (10):** inferência de tipo de variável **local**. O tipo continua estático. Use quando o lado direito já deixa o tipo óbvio.

```java
var contagem = new TreeMap<String, Integer>();
for (var c : texto.split("")) contagem.merge(c, 1, Integer::sum);
```

## Java 11 (LTS, 2018)

- **HttpClient:** HTTP/2, síncrono e assíncrono, sem dependência. Substitui `HttpURLConnection`.

```java
HttpRequest req = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).GET().build();
client.sendAsync(req, BodyHandlers.ofString()).thenApply(HttpResponse::body);
```

- **String:** `isBlank`, `strip` (entende Unicode, ao contrário de `trim`), `lines`, `repeat`.
- **`Files.readString`/`writeString`**, **`Predicate.not`**, `Optional.isEmpty`, `var` em parâmetro de lambda.
- **Rodar arquivo `.java` direto:** `java Hello.java`, sem `javac`.
- Saíram do JDK: Java EE (JAXB, JAX-WS) e CORBA. Se um projeto 8 quebra ao migrar, costuma ser isso.

## Java 12 a 16

- **Switch expression (14):** devolve valor, usa `->`, sem fall-through, e com enum o compilador cobra todos os casos. `yield` devolve valor de dentro de um bloco.

```java
String tipo = switch (dia) {
    case SAB, DOM -> "fim de semana";
    case SEX -> { yield "quase"; }
    default -> "útil";
};
```

- **Text blocks (15):** `"""` multilinha. A indentação comum é removida, `\` no fim junta linhas, e `.formatted(...)` substitui `String.format`.
- **Records (16):** classe de dados imutável com construtor, acessores, `equals`/`hashCode`/`toString`. Construtor compacto para validar. Imutabilidade é **rasa**: um `List` dentro do record ainda pode mudar (use `List.copyOf` no construtor).

```java
record Dinheiro(long centavos, String moeda) {
    Dinheiro { if (centavos < 0) throw new IllegalArgumentException(); moeda = moeda.toUpperCase(); }
}
```

- **Pattern matching no `instanceof` (16):** `if (o instanceof String s && !s.isBlank())`, sem cast.
- **Helpful NullPointerException (14):** a mensagem diz qual parte de `a.b().c()` era null.
- **APIs:** `Collectors.teeing` (12), `Stream.toList()` (16, já imutável), `String.indent`/`transform` (12), formato compacto de número (12).
- **ZGC e Shenandoah** prontos para produção (15): GC com pausas de milissegundos para heaps grandes.

## Java 17 (LTS, 2021)

- **Sealed classes:** `sealed interface Pagamento permits Pix, Cartao, Boleto`. Só os tipos listados podem implementar. Combina com records para modelar "um destes casos" (tipo soma). Subtipo precisa ser `final`, `sealed` ou `non-sealed`.
- Encapsulamento forte do JDK passa a ser obrigatório (sem `--illegal-access`). Spring Boot 3 exige 17 no mínimo.

## Java 18 a 20

- **UTF-8 padrão (18):** `Charset.defaultCharset()` é UTF-8 em qualquer SO. Acabou o problema de acento no Windows.
- **`jwebserver` (18):** servidor de arquivos estáticos de linha de comando.
- `ExecutorService` vira `AutoCloseable` (19): dá para usar em try-with-resources, e o `close()` espera as tarefas.
- `Locale.of` (19). Virtual threads e record patterns passaram por preview no 19 e 20.

## Java 21 (LTS, 2023): pattern matching completo e virtual threads

- **Pattern matching no switch + record patterns.** Sobre um tipo selado, o switch é exaustivo **sem `default`**: se surgir um tipo novo, o código para de compilar. `when` é a guarda e `case null` passa a ser permitido.

```java
return switch (pagamento) {
    case Pix _ -> "0%";
    case Cartao(var bandeira, int n) when n > 1 -> "4% em " + n + "x";
    case Cartao c -> "2%";
    case Boleto(Endereco(var cidade, var uf)) when uf.equals("SP") -> "R$ 2,50";
    case Boleto b -> "R$ 3,50";
};
```

Esse trio (sealed + record + switch com pattern) é o "Data-Oriented Programming" do Java: dados imutáveis, casos fechados, e o compilador checando que todos foram tratados.

- **Sequenced collections:** `getFirst`, `getLast`, `addFirst`, `reversed()` (uma view) em `List`, `Deque`, `LinkedHashSet`, `LinkedHashMap`, `TreeMap`... Acabou o `list.get(list.size() - 1)`.
- **Virtual threads:** threads baratas gerenciadas pela JVM. Quando bloqueiam em I/O, liberam a thread do SO. Modelo "uma thread por requisição" volta a escalar, sem reativo.

```java
try (var exec = Executors.newVirtualThreadPerTaskExecutor()) {
    for (int i = 0; i < 10_000; i++) exec.submit(() -> { Thread.sleep(200); return null; });
}   // 10 mil tarefas de 200 ms em ~0,3 s
```

Regras: não faça pool de virtual threads (crie uma por tarefa); limite o **recurso** com `Semaphore`; não ajuda em trabalho de CPU; cuidado com `ThreadLocal` pesado (milhões de threads = milhões de cópias). No Spring Boot 3.2+: `spring.threads.virtual.enabled=true`.

- **Generational ZGC**, `Math.clamp`, `StringBuilder.repeat`, `String.splitWithDelimiters`.

## Java 22 (2024)

- **Variáveis e patterns sem nome, `_` (final):** "existe, mas não vou usar". Em `catch (Exception _)`, lambdas `(a, _) -> a`, patterns `Ponto(int x, _)` e `case Pix _`.
- **Foreign Function & Memory API (final):** substituto do JNI. Chama função C direto do Java e manipula memória fora do heap com segurança (`Arena` controla quando a memória é liberada).

```java
MethodHandle strlen = linker.downcallHandle(linker.defaultLookup().find("strlen").orElseThrow(),
        FunctionDescriptor.of(JAVA_LONG, ADDRESS));
try (Arena arena = Arena.ofConfined()) {
    long n = (long) strlen.invokeExact(arena.allocateFrom("Java 22"));   // 7
}
```

- **Rodar programa de vários arquivos `.java`** sem compilar (`java Main.java` acha as outras classes).
- **Em preview no 22** (precisam de `--enable-preview`, não estão no projeto): statements antes de `super(...)`, Stream Gatherers, classes implícitas com `void main()`, Structured Concurrency, Scoped Values, String Templates.

## O que aconteceu depois (23 a 25)

Só para situar: o **25 (set/2025) é a LTS atual**. Do preview do 22, viraram finais: Stream Gatherers (24), Scoped Values, statements antes de `super` e o `void main()` sem classe (25). String Templates foram retiradas no 23. No 24, virtual threads deixaram de "prender" a thread do SO dentro de `synchronized`. Structured Concurrency seguia em preview.

---

## Conceitos avançados (pacote `avancado`)

**Generics**

- **PECS (Producer Extends, Consumer Super):** quem você só lê é `? extends T`; quem você só escreve é `? super T`. `copiar(List<? extends T> origem, List<? super T> destino)` aceita copiar `List<Integer>` para `List<Object>`.
- **Invariância:** `List<Integer>` não é `List<Number>`. Por isso `somar(List<? extends Number>)`.
- **Bound recursivo:** `<T extends Comparable<? super T>> T maior(...)`. O `? super T` é o que deixa `LocalDate` (que implementa `Comparable<ChronoLocalDate>`) funcionar.
- **Type erasure:** o `T` some em runtime. Não dá `new T()` nem `instanceof List<String>`. Quem precisa do tipo recebe `Class<T>` (type token).
- **Resultado genérico com sealed + records:** `Resultado<T>` = `Ok<T>` ou `Erro<T>`, com `map` implementado por switch exaustivo.

**Concorrência moderna**

| Em vez de | Use |
|---|---|
| `new Thread(...)` | `ExecutorService` (virtual threads para I/O) em try-with-resources |
| `synchronized` com I/O dentro (até o 23) | `ReentrantLock` |
| `AtomicLong` com muita escrita | `LongAdder` |
| `map.get` + `map.put` | `ConcurrentHashMap.merge` / `compute` |
| `future.get()` sem limite | `orTimeout` / `completeOnTimeout` (9) |
| pool de virtual threads | uma por tarefa + `Semaphore` no recurso |

Outros temas avançados que vale revisar por fora: modelo de memória (`volatile`, happens-before), `equals`/`hashCode` em entidades JPA, `String` interning e `StringBuilder`, GC (G1 x ZGC) e flags de container (`-XX:MaxRAMPercentage`).

## Exercícios

1. **Streams:** em `Java8`, devolva o cliente com maior gasto total como `Optional<String>` (dica: `groupingBy` + `entrySet().stream().max(...)`).
2. **Records:** crie `record Periodo(LocalDate inicio, LocalDate fim)` que rejeita fim antes do início e tem `boolean contem(LocalDate)`.
3. **Sealed + switch:** adicione `record Cripto(String moeda)` ao `Pagamento` de `Java18a21` e veja o compilador apontar o switch. Depois trate o caso.
4. **Sequenced:** implemente um histórico "últimos N acessos" com `LinkedHashSet` usando `addLast`, `removeFirst` e `reversed()`.
5. **Virtual threads:** em `Java18a21`, troque o executor de virtual threads por `Executors.newFixedThreadPool(10)` em `milharesDeTarefas` e compare o tempo de 1.000 tarefas.
6. **FFM:** chame a função `abs` ou `toupper` da libc com a FFM API.
