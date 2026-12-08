# 03 - DSLs e interoperabilidade (a base da migração gradual)

Este módulo tem **Java e Kotlin no mesmo source set**. O Gradle compila o Kotlin primeiro (lendo os `.java`) e depois o `javac` (enxergando as classes Kotlin). É exatamente assim que você migra um projeto aos poucos, arquivo por arquivo.

## DSLs (`C01_Dsl.kt`)

- `Dinheiro` (value class) com `operator fun plus/minus/times/compareTo` e `100.reais` (extension property)
- DSL de pedido com **lambda com receiver** (`PedidoBuilder.() -> Unit`) e `@DslMarker`
- mini DSL de HTML com `+"texto"` (`unaryPlus`)
- `operator fun invoke` e `infix fun`
- `buildString` / `buildList` da stdlib

É o mesmo mecanismo do `build.gradle.kts`, do `coRouter {}` do Spring (módulo 05) e da DSL do MockMvc (módulo 04).

## Kotlin chamado pelo Java (`C02_KotlinParaJava.kt` + `legado/UsoNoJava.java`)

| Kotlin | Sem anotação, o Java vê | Com anotação |
|---|---|---|
| funções top-level em `Arquivo.kt` | `ArquivoKt.f()` | `@file:JvmName("Precos")` → `Precos.f()` |
| parâmetros com valor padrão | só a versão completa | `@JvmOverloads` |
| `companion object { fun criar() }` | `Classe.Companion.criar()` | `@JvmStatic` |
| `val nome` | `getNome()` | `@JvmField` → campo público |
| `var ativo: Boolean` | `getAtivo()` (!) | nomeie `isAtivo` → `isAtivo()` |
| lança `IOException` | Java não consegue dar catch | `@Throws(IOException::class)` |
| parâmetro não nulo | Java passa null → NPE na entrada | use `String?` se null for válido |

## Java chamado pelo Kotlin (`C03_KotlinUsandoJava.kt` + `legado/*.java`)

- getters/setters viram propriedades (`cliente.nome`, `cliente.isAtivo`)
- `@NullMarked` + `@Nullable` (JSpecify) viram `String` / `String?` de verdade
- sem anotação, o retorno é **platform type** (`String!`): declare `String?` explicitamente
- checked exceptions não são obrigatórias; interfaces funcionais Java aceitam lambda (SAM)

Há também um teste **escrito em Java** (`src/test/java`) testando as classes Kotlin.

## Exercícios (4)

```bash
./gradlew :03-dsls-interop:exercicios
./gradlew :03-dsls-interop:exercicios -Psolucoes
```
