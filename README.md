# Java Moderno: do 8 ao 22 na prática

Exercícios para fixar as features do Java 8 ao 22.

## O que tem aqui

| Caminho | O que é |
|---|---|
| `src/main/java` | **os exercícios** (é aqui que você mexe) |
| `src/test/java` | um teste por exercício |
| `solucoes/` | gabarito, fora da compilação |
| [`docs/RESUMO.md`](docs/RESUMO.md) | resumão de revisão, versão por versão (LTS em destaque) e conceitos avançados |
| [`docs/guia.html`](docs/guia.html) | guia interativo: linha do tempo das versões, antes e depois, quiz. Baixe e abra no navegador |
| [`referencia/`](referencia) | projeto separado com exemplos prontos de cada feature (38 testes) |

Comece pelo `docs/RESUMO.md` da versão que vai praticar e depois resolva o arquivo de exercícios correspondente.

## Exercícios

Cada arquivo de exercício traz:

1. **Um bloco de conceito** no topo, em comentário: o que é a feature, a API principal e as pegadinhas.
2. **Um exemplo resolvido**, para ler, rodar e alterar.
3. **Exercícios**: métodos com `// TODO` e `throw new UnsupportedOperationException("TODO")`. O Javadoc de cada um diz o que fazer, dá um exemplo de entrada e saída e uma dica.

Cada exercício tem um teste com o mesmo número (o 2.3, por exemplo, aparece como `2.3 groupingBy + mapping`). Ao abrir o projeto, os 10 testes de exemplo passam e os 54 de exercício falham. A ideia é deixar tudo verde.

| Arquivo | Tema | Versões | Exercícios |
|---|---|---|---|
| `Ex01Lambdas` | interfaces funcionais, composição, Supplier preguiçoso, default method | 8 | 5 |
| `Ex02Streams` | filter/map, groupingBy, mapping, partitioningBy, flatMap, top N, iterate + takeWhile | 8, 9, 16 | 8 |
| `Ex03OptionalETime` | Optional (map, orElseThrow, or), Period, dia útil, fuso, Duration | 8, 9 | 7 |
| `Ex04ColecoesEStrings` | imutáveis, view x cópia, var, lines/strip/repeat, SequencedSet, getFirst/getLast | 9, 10, 11, 21 | 6 |
| `Ex05Records` | construtor compacto, imutabilidade rasa, record genérico, record local | 16 | 5 |
| `Ex06SwitchETextBlocks` | switch expression, vários rótulos, yield, text block, `\` | 14, 15 | 4 |
| `Ex07SealedEPatterns` | sealed, switch com pattern, `when`, `case null`, árvore de expressões, patterns aninhados | 17, 21 | 4 |
| `Ex08Concorrencia` | allOf, completeOnTimeout, virtual threads, Semaphore, ConcurrentHashMap.merge | 8, 9, 21 | 5 |
| `Ex09Generics` | PECS, bound recursivo, type token, método genérico, pilha genérica | — | 5 |
| `Ex10Java22` | `_` em catch, lambda e pattern; FFM chamando `abs` da libc e memória fora do heap | 22 | 5 |

## Trilha Kotlin para quem já sabe Java

Trilha independente em [`kotlin-para-java/`](kotlin-para-java/README.md), com build Gradle próprio (não usa o `pom.xml` da raiz).

| Módulo | Tema |
|---|---|
| `01-fundamentos` | Java → Kotlin: null safety, data class, sealed, extension functions, coleções |
| `02-coroutines` | de `CompletableFuture` e virtual threads para coroutines e Flow |
| `03-dsls-interop` | DSLs e Java e Kotlin no mesmo módulo |
| `04-migracao-spring` | a mesma API Spring Boot em Java e em Kotlin |
| `05-webflux-coroutines` | WebFlux, R2DBC e coroutines |

```bash
cd kotlin-para-java && ./gradlew test    # todos os testes (04 e 05 precisam de Docker)
./gradlew :01-fundamentos:exercicios     # dentro de kotlin-para-java/; falha até você resolver
```

Mais detalhes no [README da trilha](kotlin-para-java/README.md) e no [guia publicado](https://claude.ai/artifact/5Vn3JVWUwphsf3dzAFKVDE).

## Como abrir

Requisitos: **JDK 22 ou mais novo** (testado no 25) e Maven 3.9+.

- **IntelliJ IDEA:** *File > Open* e escolha o `pom.xml` (abra "as Project"). Em *Project Structure > Project*, defina SDK 22+ e *Language level* 22. Os ícones verdes ao lado de cada `@Test` rodam um exercício por vez.
- **VS Code:** instale o *Extension Pack for Java* e abra a pasta. Os testes aparecem na aba *Testing*.
- **Eclipse:** *Import > Existing Maven Projects*. A versão precisa suportar Java 22.

## Estudar em qualquer computador

- **Sem instalar nada:** no GitHub, *Code > Codespaces > Create codespace on main*. Abre um VS Code no navegador com JDK 25 e Maven (configurado em `.devcontainer/`).
- **Na sua máquina:** `git clone` do repositório, abra o `pom.xml` na IDE.
- Ao terminar uma sessão: `git add -A && git commit -m "resolvi Ex02" && git push`. No outro computador, `git pull`.

## Como praticar

```bash
mvn test                                  # tudo (no começo, 54 falhas)
mvn test -Dtest=Ex02StreamsTest           # um arquivo
mvn test -Dtest='Ex02StreamsTest#ex3'     # um exercício
mvn test -Psolucoes                       # roda os mesmos testes contra o gabarito (64 verdes)
```

Um ciclo sugerido para cada exercício:

1. Leia o bloco de conceito e o exemplo resolvido do arquivo.
2. Rode o teste do exercício e veja ele falhar.
3. Resolva **sem olhar a solução**. Na IDE, use o autocomplete para explorar a API (`Collectors.`, `Optional.`, `Stream.`).
4. Com o teste verde, compare com `solucoes/` e tente outra forma de resolver (com laço, com stream, com outro coletor).

Ordem sugerida: 01 → 02 → 03 → 04 → 05 → 06 → 07 → 09 → 08 → 10. Deixe concorrência e FFM por último.

## Comandos úteis

Os comandos abaixo funcionam no PowerShell. Mantenha as aspas nos argumentos `-D...`: sem elas, o PowerShell pode quebrar o argumento.

### Exemplos prontos (pasta `referencia/`)

A partir da raiz do repositório, entre na pasta com `cd referencia`.

| O que faz | Comando |
|---|---|
| Rodar o Java 8 sem Maven | `java src/main/java/com/estudo/java/java08/Java8.java` |
| Rodar o Java 8 com Maven | `mvn -q compile exec:java "-Dexec.mainClass=com.estudo.java.java08.Java8"` |
| Rodar todas as demos | `mvn -q compile exec:java` |
| Rodar todos os testes | `mvn test` |
| Testar só o Java 8 | `mvn test "-Dtest=Java8Test"` |

Outras versões:

```powershell
java src/main/java/com/estudo/java/java11/Java9a11.java
java src/main/java/com/estudo/java/java17/Java12a17.java
java src/main/java/com/estudo/java/java21/Java18a21.java
java src/main/java/com/estudo/java/java22/Java22.java
```

O `Java22` mostra avisos (`WARNING`) sobre acesso nativo. São esperados e não impedem a execução.

### Exercícios (raiz do repositório)

| O que faz | Comando |
|---|---|
| Todos os exercícios | `mvn test` |
| Um arquivo | `mvn test "-Dtest=Ex02StreamsTest"` |
| Um exercício | `mvn test "-Dtest=Ex02StreamsTest#ex3"` |
| Conferir o gabarito | `mvn clean test -Psolucoes` |

### Gerais

| O que faz | Comando |
|---|---|
| Ver a versão do Java usada | `java -version` |
| Apagar os compilados e testar do zero | `mvn clean test` |
| Experimentar um trecho de código | `jshell` (para sair: `/exit`) |

Se o Maven disser que `JAVA_HOME` não está definido corretamente, aponte a variável para a pasta de um JDK 22 ou mais novo e reabra o terminal (no VS Code, feche todas as janelas).

## Gabarito

A pasta `solucoes/` tem os mesmos arquivos já resolvidos. Ela fica fora do código compilado por padrão, então a IDE mostra os arquivos como texto comum, sem conflito de classes. O perfil `-Psolucoes` troca a pasta de código para o gabarito. Ele serve para provar que os testes estão certos e para comparar com a sua versão.

Para recomeçar um arquivo do zero, copie de volta a versão com TODO do zip original.

## Desafios extras (sem teste)

- `Ex02`: refaça o 2.4 sem `totalPorCliente`, em um único pipeline com `collectingAndThen`.
- `Ex05`: transforme `Intervalo` para usar `LocalDate` e adicione `long dias()`.
- `Ex07`: adicione `record Div(Expr esq, Expr dir)` ao `Expr` e veja onde o compilador reclama. Trate a divisão por zero devolvendo `Optional<Integer>` num novo `avaliarSeguro`.
- `Ex08`: troque o executor de virtual threads do 8.3 por `Executors.newFixedThreadPool(50)` e compare o tempo.
- `Ex10`: chame `toupper` da libc para cada caractere de uma String.
