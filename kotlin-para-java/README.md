# Kotlin para quem já sabe Java (com Spring Boot)

Trilha de migração Java → Kotlin: cada conceito aparece como **"em Java você faz assim, em Kotlin fica assim"**, e o módulo 04 migra uma API Spring Boot Java real para Kotlin, lado a lado.

Tudo foi conferido em dezembro de 2026 e roda com estas versões:

| Peça | Versão | Observação |
|---|---|---|
| Kotlin | 2.5.0 (02/12/2026) | compilador exige JDK 17+ para rodar |
| JDK (toolchain) | 25 | o Gradle baixa sozinho se não estiver instalado (foojay) |
| Gradle | 9.8.1 (wrapper incluso) | build em **Kotlin DSL** (`build.gradle.kts`) |
| Spring Boot | 4.2.0 (Spring Framework 7.1) | baseline Kotlin 2.2, JSpecify, Jackson 3 |
| kotlinx.coroutines | 1.11.0 | |
| Testes | JUnit 6, kotlin.test, MockK 1.14 + springmockk 5, Testcontainers 2.0 | Postgres 18 |

## Como rodar

```bash
./gradlew test                                   # todos os testes de todos os módulos (precisa de Docker para 04 e 05)
./gradlew :01-fundamentos:test                   # um módulo só
./gradlew :01-fundamentos:exercicios             # seus exercícios (falham até você resolver)
./gradlew :01-fundamentos:exercicios -Psolucoes  # gabarito
docker compose up -d                             # bancos para subir as APIs 04 e 05
./gradlew :04-migracao-spring:api-java:bootRun   # API Java na 8080
./gradlew :04-migracao-spring:api-kotlin:bootRun # mesma API em Kotlin na 8081
./gradlew :05-webflux-coroutines:bootRun         # WebFlux na 8082
```

No IntelliJ: **File > Open** na pasta raiz. Cada arquivo de lição (`A01_...kt`, `B01_...kt`) tem um `fun main()` com o ícone verde para rodar.

## Módulos

| # | Módulo | O que você migra do Java | Testes | Exercícios |
|---|---|---|---|---|
| 01 | [fundamentos](01-fundamentos/README.md) | val/var, when, null safety, data class no lugar de Lombok/record, sealed, extension functions, coleções no lugar de Streams, scope functions, delegação | 25 | 10 |
| 02 | [coroutines](02-coroutines/README.md) | CompletableFuture e virtual threads → suspend, async, concorrência estruturada, Flow, Channel | 16 | 5 |
| 03 | [dsls-interop](03-dsls-interop/README.md) | builders → DSLs, operadores; Java e Kotlin no mesmo módulo (@JvmStatic, @JvmOverloads, platform types, JSpecify) | 11 | 4 |
| 04 | [migracao-spring](04-migracao-spring/README.md) | **a mesma API REST + JPA em Java (Lombok, Mockito) e em Kotlin (MockK)**, com o passo a passo da migração | 7 + 8 | roteiro |
| 05 | [webflux-coroutines](05-webflux-coroutines/README.md) | Mono/Flux → suspend/Flow, R2DBC, coRouter, SSE | 9 | roteiro |

## Roteiro sugerido (cerca de 2 semanas, 1 a 2 horas por dia)

1. **01** inteiro, rodando cada `main()` e fazendo os exercícios. É a base de tudo.
2. **03**, parte de interop (C02 e C03): é o que permite migrar aos poucos.
3. **04**: leia `api-java` primeiro, depois `api-kotlin` arquivo por arquivo, seguindo o README.
4. **02**: coroutines com calma (os testes com tempo virtual ajudam a entender).
5. **05**: junta coroutines com Spring.

## Checklist para migrar um projeto Spring Boot Java seu

1. **Build:** adicione `kotlin("jvm")`, `kotlin("plugin.spring")`, `kotlin("plugin.jpa")` (se tiver JPA), `kotlin-reflect` e `jackson-module-kotlin`. Com Maven, é o `kotlin-maven-plugin` com os compiler plugins `spring` e `jpa` (exemplo no README do 04).
2. **Compilador:** `-Xannotation-default-target=param-property` (validação em parâmetros de data class).
3. **Anote o Java com JSpecify** (`@NullMarked` + `@Nullable`) antes de migrar: o Kotlin passa a enxergar a nulidade certa.
4. **Migre de fora para dentro:** DTOs (record → data class) e testes primeiro, depois services, controllers e por último entidades JPA.
5. Use o conversor do IntelliJ (**Code > Convert Java File to Kotlin File**, `Ctrl+Alt+Shift+K`) e depois limpe: tire `!!`, troque `Optional` por `T?`, `stream()` por operações de coleção, getters por propriedades.
6. **Tire o Lombok** quando a última classe que dependia dele for migrada.
7. Troque Mockito por **MockK** (+ springmockk) e `perform(...)` pela **DSL do MockMvc**.

## Pegadinhas que os testes deste repositório mostram

- Classe Kotlin é `final`: sem `plugin.spring` o Spring não cria proxy de `@Transactional`/`@Configuration`.
- Entidade JPA não deve ser `data class` (equals/hashCode por todos os campos). Use `class` com `var`.
- Com `allOpen`, `private set` não compila em entidade: use `protected set` (04, `Livro.kt`).
- `findByIdOrNull` é extension: não dá para mockar, mocke `findById` (04, `EmprestimoServiceTest.kt`).
- Platform type (`String!`) do Java sem anotação compila como não nulo e explode em runtime (03, `C03`).
- Propriedade Kotlin `ativo` vira `getAtivo()` no Java; para `isAtivo()` nomeie `isAtivo` (03, `C02`).
- JSON sem campo obrigatório: no Java chega `null`, no Kotlin o Jackson recusa antes da validação (04, `Erros.kt`).
- `catch (e: Exception)` em coroutine engole o cancelamento: relance `CancellationException` (02, `B02`).
