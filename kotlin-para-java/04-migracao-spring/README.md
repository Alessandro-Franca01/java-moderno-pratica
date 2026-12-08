# 04 - Migrando uma API Spring Boot de Java para Kotlin

Dois subprojetos com **a mesma API** (biblioteca: livros, empréstimos, devolução com multa), o mesmo banco (Postgres 18 + Flyway) e os mesmos cenários de teste:

| | `api-java` (antes) | `api-kotlin` (depois) |
|---|---|---|
| Linguagem | Java 25 + Lombok | Kotlin 2.5, sem Lombok |
| Porta | 8080 | 8081 |
| Arquivos de código | 15 | 10 |
| Linhas de código (sem imports e comentários) | 261 | 233 (com um handler de erro a mais) |
| Mocks | Mockito (`@MockitoBean`) | MockK (`@MockkBean`) |
| MockMvc | `perform(get(...)).andExpect(...)` | DSL `mvc.get(...) { }.andExpect { }` |
| Testes | 7 | 8 (um a mais: JSON sem campo obrigatório) |

A economia de linhas é modesta porque o Lombok já escondia muito do Java. O ganho real está no que o compilador passa a garantir: nulidade explícita (`LocalDate?`), estado protegido, sem gerador de código e testes mais legíveis.

Rode as duas e compare as respostas com o `requests.http` (troque a porta):

```bash
docker compose up -d            # na raiz
./gradlew :04-migracao-spring:api-java:bootRun
./gradlew :04-migracao-spring:api-kotlin:bootRun
```

## Endpoints

`GET /livros?autor=`, `GET /livros/{id}`, `POST /livros`, `PUT /livros/{id}`, `DELETE /livros/{id}`, `POST /livros/{id}/emprestimos`, `POST /emprestimos/{id}/devolucao`, `GET /emprestimos/atrasados`. Erros em `ProblemDetail` (RFC 9457).

## Passo a passo da migração (siga abrindo os dois arquivos lado a lado)

### 1. Build (`build.gradle.kts`)
Diferenças marcadas com `(*)` em `api-kotlin/build.gradle.kts`:
- plugins `kotlin("jvm")`, `kotlin("plugin.spring")` (abre classes do Spring) e `kotlin("plugin.jpa")` (construtor sem argumentos para entidades)
- `allOpen` para `@Entity`/`@Embeddable`/`@MappedSuperclass` (proxies do Hibernate)
- `kotlin-reflect` e `tools.jackson.module:jackson-module-kotlin` (Jackson 3 no Boot 4)
- `-Xannotation-default-target=param-property`: `@NotBlank val titulo` passa a valer no campo (antes era preciso `@field:NotBlank`)
- Lombok sai; Mockito sai (trocado por MockK + springmockk)

Se o seu projeto é Maven, o equivalente é:

```xml
<plugin>
  <groupId>org.jetbrains.kotlin</groupId>
  <artifactId>kotlin-maven-plugin</artifactId>
  <configuration>
    <args><arg>-Xannotation-default-target=param-property</arg></args>
    <compilerPlugins>
      <plugin>spring</plugin>
      <plugin>jpa</plugin>
      <plugin>all-open</plugin>
    </compilerPlugins>
    <pluginOptions>
      <option>all-open:annotation=jakarta.persistence.Entity</option>
    </pluginOptions>
  </configuration>
  <dependencies>
    <dependency><groupId>org.jetbrains.kotlin</groupId><artifactId>kotlin-maven-allopen</artifactId><version>${kotlin.version}</version></dependency>
    <dependency><groupId>org.jetbrains.kotlin</groupId><artifactId>kotlin-maven-noarg</artifactId><version>${kotlin.version}</version></dependency>
  </dependencies>
</plugin>
```
(com `<sourceDirectory>src/main/kotlin</sourceDirectory>` e a execução `compile` antes do `maven-compiler-plugin` se ainda houver Java).

### 2. Aplicação e configuração (`BibliotecaApplication`)
- `SpringApplication.run(X.class, args)` → `runApplication<X>(*args)` numa `fun main` top-level
- `record BibliotecaProperties` → `data class` com valores padrão
- `@Bean Clock` → **`BeanRegistrarDsl`** do Spring 7 (registro de beans por DSL; aceita `if`, `for`, `profile`)

### 3. DTOs (`LivroDtos`, `EmprestimoDtos`)
- `record` → `data class`; anotações de validação direto no parâmetro
- `static LivroResponse de(Livro)` → extension `fun Livro.paraResponse()`
- campos que podem ser nulos ficam explícitos: `dataDevolucao: LocalDate?`

### 4. Entidades (`Livro`, `Emprestimo`)
- `class` comum (não `data class`), `var` onde o Hibernate escreve, `id: Long? = null`
- `@Getter @Setter @NoArgsConstructor` somem
- `protected set` para estado que só muda por método de negócio (`private set` não compila com allOpen)
- `if (!disponivel) throw new IllegalStateException(...)` → `check(disponivel) { ... }`

### 5. Repositórios
- iguais; bônus: `findByIdOrNull(id)` (Spring Data Kotlin) e métodos que devolvem `Livro?` no lugar de `Optional`
- JPQL em raw string `"""..."""`

### 6. Services
- `@RequiredArgsConstructor` + `private final` → construtor primário `class X(private val repo: Repo)`
- `@Slf4j` → `LoggerFactory.getLogger(javaClass)`
- `findById(id).orElseThrow(() -> new X())` → `findByIdOrNull(id) ?: throw X()`
- três setters → `apply { titulo = ...; autor = ... }`
- `stream().map(...).toList()` → `map { }`

### 7. Controllers e erros
- `@RequestParam(required = false) String autor` → `@RequestParam autor: String?`
- endpoints de uma linha com `=`
- `ErrosHandler`: `LinkedHashMap` + `forEach` → `associate { it.field to it.defaultMessage }`
- **novo handler** `HttpMessageNotReadableException`: em Kotlin, JSON sem `autor` falha na desserialização (o tipo é `String`, não nulo), antes do Bean Validation

### 8. Testes
- `@MockitoBean` → `@MockkBean`; `when(...).thenReturn(...)` → `every { ... } returns ...`
- `@ExtendWith(MockitoExtension)` + `@Mock` + `@BeforeEach` → propriedades `mockk<T>()` (o JUnit cria a classe de novo a cada teste)
- injeção por construtor no teste: `class XTest(@Autowired val mvc: MockMvc)`
- nomes com crase: ``fun `devolucao com atraso gera multa`()``
- **pegadinha:** `findByIdOrNull` é extension (estática) e não pode ser mockada; mocke `findById` devolvendo `Optional`

## Para praticar

1. Adicione `GET /livros/{id}/emprestimos` (histórico) nas **duas** versões e compare o esforço.
2. Troque `LivroResponse` por um `@JvmInline value class LivroId` no id e veja o que muda no Jackson.
3. Migre só o `EmprestimoService` do `api-java` para Kotlin dentro do próprio `api-java` (adicione o plugin Kotlin lá): projeto misto, como no módulo 03.
4. Escreva o `LivroService` com `suspend fun` (o Spring MVC aceita) e chame o repositório com `withContext(Dispatchers.IO)`.
