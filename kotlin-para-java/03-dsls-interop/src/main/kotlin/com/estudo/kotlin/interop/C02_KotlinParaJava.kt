@file:JvmName("Precos") // sem isso o Java veria a classe "C02_KotlinParaJavaKt"

package com.estudo.kotlin.interop

import java.io.IOException
import java.math.BigDecimal
import java.math.RoundingMode

/*
 * C02 - Escrevendo Kotlin que o Java consome bem
 * ===============================================
 * Durante a migração, o código Java que ainda não foi migrado chama o Kotlin novo.
 * Algumas anotações deixam essa API natural para o Java:
 *
 *   Kotlin                                  | Java enxerga (sem anotação)        | com anotação
 *   função top-level em Arquivo.kt         | ArquivoKt.funcao()                  | @file:JvmName("Nome") -> Nome.funcao()
 *   fun f(a: Int, b: Int = 0)               | só f(a, b)                          | @JvmOverloads -> f(a) e f(a, b)
 *   companion object { fun criar() }        | Classe.Companion.criar()            | @JvmStatic -> Classe.criar()
 *   companion object { val X = 1 }          | Classe.Companion.getX()             | const val (primitivo/String) ou @JvmField
 *   val nome: String (propriedade)          | getNome()                           | @JvmField -> campo público nome
 *   var ativo: Boolean                       | getAtivo() / setAtivo()  (pegadinha!) | nomeie isAtivo -> isAtivo()/setAtivo()
 *   fun ler() lançando IOException           | Java não pode dar catch(IOException) | @Throws(IOException::class)
 *   parâmetro String (não nulo)              | Java pode passar null -> o Kotlin lança NullPointerException na entrada
 *   value class como parâmetro               | nome da função "mangled" (ex.: f-abc123), invisível no Java
 *
 * Veja UsoNoJava.java (src/main/java) chamando tudo isto.
 */

/** Java: Precos.aplicarImposto(valor) e Precos.aplicarImposto(valor, aliquota). */
@JvmOverloads
fun aplicarImposto(valor: BigDecimal, aliquota: BigDecimal = BigDecimal("0.10")): BigDecimal =
    (valor + valor * aliquota).setScale(2, RoundingMode.HALF_EVEN)

class CatalogoKotlin @JvmOverloads constructor(
    @JvmField val nome: String,          // Java: catalogo.nome (campo, sem getter)
    var isAtivo: Boolean = true,         // Java: isAtivo()/setAtivo(...). Se fosse "ativo", seria getAtivo()
    val produtos: List<String> = emptyList(), // Java: getProdutos() -> java.util.List (somente leitura em Kotlin, mas mutável no Java!)
) {
    companion object {
        const val VERSAO = "2.0-kotlin"    // Java: CatalogoKotlin.VERSAO (constante de verdade)

        @JvmStatic
        fun padrao(): CatalogoKotlin = CatalogoKotlin("Padrão", produtos = listOf("Livro", "Caneta"))

        fun semJvmStatic(): String = "chame como CatalogoKotlin.Companion.semJvmStatic() no Java"
    }

    /** @Throws gera o "throws IOException" na assinatura para o Java poder fazer catch. */
    @Throws(IOException::class)
    fun exportar(destino: String): String {
        if (destino.isBlank()) throw IOException("destino vazio")
        return "${produtos.size} produtos exportados para $destino"
    }

    /** Parâmetro nulo explícito: o Java pode passar null aqui sem problemas. */
    fun buscar(termo: String?): List<String> =
        if (termo.isNullOrBlank()) produtos else produtos.filter { it.contains(termo, ignoreCase = true) }
}
