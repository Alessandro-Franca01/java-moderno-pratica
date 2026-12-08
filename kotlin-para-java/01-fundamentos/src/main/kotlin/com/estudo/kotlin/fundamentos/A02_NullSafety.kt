package com.estudo.kotlin.fundamentos

/*
 * A02 - Null safety: o maior ganho da migração
 * =============================================
 * Em Java, qualquer referência pode ser null e você descobre em produção (NPE).
 * Em Kotlin, nulidade faz parte do TIPO:
 *   String   -> nunca é null (o compilador garante)
 *   String?  -> pode ser null, e o compilador obriga você a tratar
 *
 * Mapa Java -> Kotlin
 *   if (x != null) x.foo()                 -> x?.foo()
 *   x != null ? x : padrao                 -> x ?: padrao          (Elvis)
 *   Objects.requireNonNull(x)              -> x!!                  (evite! é o "quero NPE")
 *   Optional<T>                             -> T?                   (sem objeto embrulhando)
 *   opt.map(f).orElse(p)                   -> x?.let(f) ?: p
 *   opt.orElseThrow(() -> new X())         -> x ?: throw X()
 *   instanceof + cast                       -> smart cast automático
 *   campo injetado depois (setter/@Autowired) -> lateinit var
 */

data class Endereco(val rua: String, val cidade: String?)
data class Cliente(val nome: String, val email: String?, val endereco: Endereco?)

/**
 * Navegação segura em cadeia.
 * JAVA:
 *   if (c != null && c.getEndereco() != null && c.getEndereco().getCidade() != null)
 *       return c.getEndereco().getCidade().toUpperCase();
 *   return "SEM CIDADE";
 * JAVA com Optional:
 *   return Optional.ofNullable(c).map(Cliente::getEndereco).map(Endereco::getCidade)
 *       .map(String::toUpperCase).orElse("SEM CIDADE");
 */
fun cidadeEmMaiusculas(cliente: Cliente?): String =
    cliente?.endereco?.cidade?.uppercase() ?: "SEM CIDADE"

/** Elvis com throw/return: o "orElseThrow" do Kotlin. */
fun emailObrigatorio(cliente: Cliente): String =
    cliente.email ?: throw IllegalArgumentException("cliente ${cliente.nome} sem e-mail")

/** Elvis com return antecipado (guard clause). */
fun dominioDoEmail(cliente: Cliente): String {
    val email = cliente.email ?: return "desconhecido"
    // daqui para baixo "email" é String (não nulo): smart cast
    return email.substringAfter('@')
}

/**
 * let executa o bloco só se não for null (como Optional.ifPresent / map).
 * O retorno do let é o retorno do bloco.
 */
fun tamanhoDoEmail(cliente: Cliente): Int? = cliente.email?.let { it.length }

/**
 * Smart cast: depois de checar o tipo (is) ou null, o compilador já trata a variável
 * como o tipo verificado. Nada de cast manual.
 * JAVA 16+: if (obj instanceof String s) return s.length();   (pattern matching parecido)
 */
fun descrever(valor: Any?): String = when (valor) {
    null -> "nulo"
    is String -> "texto com ${valor.length} caracteres"   // valor já é String aqui
    is Int -> "inteiro, dobro = ${valor * 2}"
    is List<*> -> "lista com ${valor.size} itens"
    else -> "outro: ${valor::class.simpleName}"
}

/** Coleções: filtrar nulos é uma chamada só. */
fun emailsValidos(clientes: List<Cliente>): List<String> = clientes.mapNotNull { it.email }

/**
 * lateinit: para campos que não dá para inicializar no construtor
 * (ex.: injeção por setter, @BeforeEach em testes). Acessar antes de atribuir
 * lança UninitializedPropertyAccessException, com mensagem clara, em vez de NPE.
 */
class Servico {
    lateinit var repositorio: String

    fun pronto() = this::repositorio.isInitialized
}

/** Conversões seguras: as? devolve null em vez de lançar ClassCastException. */
fun comoTexto(valor: Any): String? = valor as? String

fun main() {
    val ana = Cliente("Ana", "ana@exemplo.com", Endereco("Rua A", "Recife"))
    val bia = Cliente("Bia", null, Endereco("Rua B", null))
    val caio = Cliente("Caio", "caio@empresa.com.br", null)

    println(cidadeEmMaiusculas(ana))   // RECIFE
    println(cidadeEmMaiusculas(bia))   // SEM CIDADE
    println(cidadeEmMaiusculas(null))  // SEM CIDADE
    println(dominioDoEmail(caio))      // empresa.com.br
    println(dominioDoEmail(bia))       // desconhecido
    println(tamanhoDoEmail(bia))       // null
    println(emailsValidos(listOf(ana, bia, caio)))
    println(descrever("kotlin")); println(descrever(21)); println(descrever(null))
    runCatching { emailObrigatorio(bia) }.onFailure { println("erro: ${it.message}") }

    val s = Servico()
    println("pronto antes? ${s.pronto()}")
    s.repositorio = "repo"
    println("pronto depois? ${s.pronto()}")
}
