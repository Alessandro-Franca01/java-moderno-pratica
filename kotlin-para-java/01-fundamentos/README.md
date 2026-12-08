# 01 - Fundamentos: Java → Kotlin

Cada arquivo em `src/main/kotlin/com/estudo/kotlin/fundamentos` é uma lição com o código Java equivalente nos comentários e um `main()` para rodar na IDE.

| Arquivo | Assunto | Troca principal |
|---|---|---|
| `A01_Basico.kt` | val/var, templates, when, faixas, try como expressão, require/check, `==` x `===` | `switch`/ternário → `when`/`if` expressão |
| `A02_NullSafety.kt` | `T?`, `?.`, `?:`, `!!`, smart cast, `lateinit`, `as?` | `Optional` e `if (x != null)` → tipos anuláveis |
| `A03_Classes.kt` | construtor primário, propriedades, data class, object, companion, value class, sealed, enum, open | Lombok / record / builder → data class + parâmetros padrão |
| `A04_Funcoes.kt` | extension, parâmetros nomeados, lambdas, infix, inline/reified, `fun interface` | classe utilitária → extension function |
| `A05_Colecoes.kt` | List x MutableList, groupBy, partition, associateBy, fold, Sequence | `stream().collect(...)` → direto na coleção |
| `A06_ScopeEDelegacao.kt` | let/run/with/apply/also, `by lazy`, observable, delegação de classe | setters em sequência → `apply`; Decorator → `by` |

## Tabela rápida

| Java | Kotlin |
|---|---|
| `final String nome = "Ana";` | `val nome = "Ana"` |
| `String.format("Olá %s", nome)` | `"Olá $nome"` |
| `x != null ? x : padrao` | `x ?: padrao` |
| `opt.map(f).orElseThrow()` | `x?.let(f) ?: throw ...` |
| `record Produto(String nome) {}` | `data class Produto(val nome: String)` |
| `new Produto(p.nome(), novoPreco)` | `p.copy(preco = novoPreco)` |
| `public static X of(...)` | `companion object { fun of(...) }` |
| `obj instanceof String s` | `if (obj is String)` (smart cast) |
| `list.stream().filter(p).map(f).toList()` | `list.filter(p).map(f)` |
| `Collectors.groupingBy(f)` | `groupBy(f)` |
| `try (var r = ...) { }` | `r.use { }` |
| `throws IOException` | (não existe checked exception) |

## Exercícios (10)

`src/exercicios/kotlin/.../Exercicios.kt`: cada exercício mostra um trecho Java e pede a versão Kotlin idiomática no lugar do `TODO()`.

```bash
./gradlew :01-fundamentos:exercicios             # falham até você resolver
./gradlew :01-fundamentos:exercicios -Psolucoes  # gabarito em solucoes/
```

Os testes ficam em `src/test/kotlin/.../exercicios/ExerciciosTest.kt` com `@Tag("exercicio")`, por isso o `./gradlew test` normal não os roda.
