package com.estudo.kotlin.fundamentos

/*
 * A04 - Funções: extension, lambdas, infix, inline/reified
 * =========================================================
 * Mapa Java -> Kotlin
 *   StringUtils.capitalize(s)             -> s.capitalizar()       (extension function)
 *   Function<A, B> / BiFunction / Supplier -> (A) -> B, (A, B) -> C, () -> T
 *   lambda com retorno explícito           -> a última expressão é o retorno
 *   x -> x * 2                             -> { it * 2 }            (it = parâmetro único)
 *   método com builder de opções           -> parâmetros nomeados e com padrão
 *   Class<T> como parâmetro (type token)   -> inline fun <reified T>
 */

// ---------------------------------------------------------------------------
// Extension function: "adiciona" método a uma classe que você não controla.
// Por baixo vira um método estático (A04_FuncoesKt.capitalizar(String)), então
// não há mágica: é açúcar sintático para a classe utilitária do Java.
// ---------------------------------------------------------------------------
fun String.capitalizar(): String =
    split(" ").filter { it.isNotBlank() }.joinToString(" ") { palavra ->
        palavra.lowercase().replaceFirstChar { it.uppercase() }
    }

/** Extension property: propriedade calculada "pendurada" em outro tipo. */
val String.iniciais: String get() = split(" ").filter { it.isNotBlank() }.joinToString("") { it.first().uppercase() }

/** Extension em tipo anulável: pode ser chamada em null. */
fun String?.ouVazio(): String = this ?: ""

/** Extension em tipo genérico. */
fun <T> List<T>.segundoOuNull(): T? = if (size >= 2) this[1] else null

// ---------------------------------------------------------------------------
// Parâmetros padrão + nomeados substituem sobrecarga.
// JAVA: formatar(v), formatar(v, moeda), formatar(v, moeda, casas) ... 3 métodos.
// ---------------------------------------------------------------------------
fun formatarMoeda(valor: Double, simbolo: String = "R$", casas: Int = 2): String =
    "$simbolo %.${casas}f".format(valor).replace('.', ',')

// ---------------------------------------------------------------------------
// Funções de alta ordem: recebem ou devolvem funções. Tipo de função é nativo.
// JAVA: public static <T> List<T> repetir(int n, Supplier<T> gerador)
// ---------------------------------------------------------------------------
fun <T> repetir(vezes: Int, gerador: (Int) -> T): List<T> = (0 until vezes).map(gerador)

/** Devolve uma função (closure): o multiplicador fica "capturado". */
fun multiplicadorPor(fator: Int): (Int) -> Int = { it * fator }

/** Trailing lambda: se o último parâmetro é função, a lambda vai fora dos parênteses. */
fun medirTempo(rotulo: String, bloco: () -> Unit): Long {
    val inicio = System.nanoTime()
    bloco()
    val ms = (System.nanoTime() - inicio) / 1_000_000
    println("[$rotulo] levou ${ms}ms")
    return ms
}

// ---------------------------------------------------------------------------
// infix: chamada sem ponto e parênteses. "to" (cria Pair) é infix da stdlib.
// ---------------------------------------------------------------------------
infix fun Int.porcentoDe(total: Double): Double = total * this / 100

// ---------------------------------------------------------------------------
// inline + reified: o tipo genérico sobrevive (não há type erasure aqui),
// porque o corpo é copiado no ponto de chamada.
// JAVA: <T> List<T> filtrarTipo(List<?> l, Class<T> tipo) { ... tipo.isInstance(x) ... }
// ---------------------------------------------------------------------------
inline fun <reified T> List<Any>.somenteDoTipo(): List<T> = filter { it is T }.map { it as T }
// (a stdlib já tem isso: filterIsInstance<T>())

// ---------------------------------------------------------------------------
// Referência de função: ::funcao, Classe::metodo, objeto::metodo (igual ao Java).
// ---------------------------------------------------------------------------
fun ehPar(n: Int) = n % 2 == 0

// ---------------------------------------------------------------------------
// SAM conversion: uma lambda Kotlin vira qualquer interface funcional Java.
// "fun interface" é a interface funcional declarada em Kotlin.
// ---------------------------------------------------------------------------
fun interface Validador {
    fun validar(texto: String): Boolean
}

val naoVazio = Validador { it.isNotBlank() }

fun main() {
    println("  alessandro   de franca ".capitalizar())
    println("Alessandro de Franca".iniciais)
    val nulo: String? = null
    println("[${nulo.ouVazio()}]")
    println(listOf("a", "b", "c").segundoOuNull())

    println(formatarMoeda(1234.5))
    println(formatarMoeda(1234.5, casas = 0))
    println(formatarMoeda(99.9, simbolo = "US$"))

    println(repetir(3) { "item-$it" })
    val triplo = multiplicadorPor(3)
    println(triplo(7))
    medirTempo("soma") { (1..1_000_000).sum() }

    println(15 porcentoDe 200.0)
    val par: Pair<String, Int> = "idade" to 40
    println(par)

    val misturado: List<Any> = listOf(1, "dois", 3.0, "quatro", 5)
    println(misturado.somenteDoTipo<String>())
    println((1..10).filter(::ehPar))
    println(naoVazio.validar("   "))

    // java.util.function interop: lambda vira Function/Predicate automaticamente
    val predicado: java.util.function.Predicate<String> = java.util.function.Predicate { it.startsWith("k") }
    println(listOf("kotlin", "java").filter(predicado::test))
}
