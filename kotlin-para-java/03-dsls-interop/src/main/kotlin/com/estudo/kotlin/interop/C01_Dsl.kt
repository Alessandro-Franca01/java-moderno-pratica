package com.estudo.kotlin.interop

import java.math.BigDecimal
import java.math.RoundingMode

/*
 * C01 - DSLs: lambdas com receiver, operadores e infix
 * =====================================================
 * Você já usa DSLs Kotlin sem perceber: o build.gradle.kts, o router { } do Spring,
 * o MockMvc.get("/x") { }, o beans { } / BeanRegistrarDsl do Spring 7.
 *
 * A peça-chave é a LAMBDA COM RECEIVER:  bloco: PedidoBuilder.() -> Unit
 * Dentro do bloco, "this" é um PedidoBuilder, então você chama os métodos dele sem prefixo.
 *
 * Mapa Java -> Kotlin
 *   Builder fluente: new Pedido.Builder().cliente("Ana").item(...).build()
 *       -> pedido { cliente = "Ana"; item("Livro", 2) { preco = 50.reais } }
 *   a.add(b), a.multiply(b), a.compareTo(b) > 0
 *       -> a + b, a * b, a > b                          (operator fun)
 *   Money.of(5, "BRL")
 *       -> 5.reais                                      (extension property)
 *   Consumer<Builder> config
 *       -> Builder.() -> Unit                           (lambda com receiver)
 */

// ---------------------------------------------------------------------------
// 1) Value class + operadores: dinheiro sem "add/multiply" espalhado.
// ---------------------------------------------------------------------------
@JvmInline
value class Dinheiro(val valor: BigDecimal) : Comparable<Dinheiro> {
    operator fun plus(outro: Dinheiro) = Dinheiro(valor + outro.valor)
    operator fun minus(outro: Dinheiro) = Dinheiro(valor - outro.valor)
    operator fun times(qtd: Int) = Dinheiro(valor * qtd.toBigDecimal())
    override fun compareTo(other: Dinheiro) = valor.compareTo(other.valor)
    override fun toString() = "R$ " + valor.setScale(2, RoundingMode.HALF_EVEN).toPlainString().replace('.', ',')

    companion object {
        val ZERO = Dinheiro(BigDecimal.ZERO)
    }
}

val Int.reais get() = Dinheiro(toBigDecimal())
val Double.reais get() = Dinheiro(toBigDecimal())

/** Iterable<Dinheiro>.soma(): extension que usa o operador +. */
fun Iterable<Dinheiro>.soma(): Dinheiro = fold(Dinheiro.ZERO) { acc, d -> acc + d }

// ---------------------------------------------------------------------------
// 2) Type-safe builder. @DslMarker impede chamar, sem querer, um método do builder
//    "de fora" dentro de um bloco aninhado (ex.: item { cliente = "x" } não compila).
// ---------------------------------------------------------------------------
@DslMarker
annotation class PedidoDsl

data class ItemPedido(val produto: String, val quantidade: Int, val preco: Dinheiro) {
    val subtotal get() = preco * quantidade
}

data class Entrega(val cep: String, val expressa: Boolean)

data class PedidoDslResultado(val cliente: String, val itens: List<ItemPedido>, val entrega: Entrega?) {
    val total: Dinheiro get() = itens.map { it.subtotal }.soma() + (if (entrega?.expressa == true) 20.reais else Dinheiro.ZERO)
}

@PedidoDsl
class ItemBuilder(private val produto: String, private val quantidade: Int) {
    var preco: Dinheiro = Dinheiro.ZERO
    fun build() = ItemPedido(produto, quantidade, preco)
}

@PedidoDsl
class EntregaBuilder {
    var cep: String = ""
    var expressa: Boolean = false
    fun build(): Entrega {
        require(cep.matches(Regex("\\d{5}-?\\d{3}"))) { "CEP inválido: $cep" }
        return Entrega(cep, expressa)
    }
}

@PedidoDsl
class PedidoBuilder {
    var cliente: String = ""
    private val itens = mutableListOf<ItemPedido>()
    private var entrega: Entrega? = null

    fun item(produto: String, quantidade: Int = 1, bloco: ItemBuilder.() -> Unit) {
        itens += ItemBuilder(produto, quantidade).apply(bloco).build()
    }

    fun entrega(bloco: EntregaBuilder.() -> Unit) {
        entrega = EntregaBuilder().apply(bloco).build()
    }

    fun build(): PedidoDslResultado {
        require(cliente.isNotBlank()) { "cliente obrigatório" }
        require(itens.isNotEmpty()) { "pedido sem itens" }
        return PedidoDslResultado(cliente, itens.toList(), entrega)
    }
}

/** Ponto de entrada da DSL. */
fun pedido(bloco: PedidoBuilder.() -> Unit): PedidoDslResultado = PedidoBuilder().apply(bloco).build()

// ---------------------------------------------------------------------------
// 3) Mini DSL de HTML (o clássico dos tutoriais), mostrando operador unário +
//    para adicionar texto: +"conteúdo"
// ---------------------------------------------------------------------------
@DslMarker
annotation class HtmlDsl

@HtmlDsl
open class Tag(private val nome: String) {
    private val filhos = mutableListOf<Any>()

    protected fun <T : Tag> filho(tag: T, bloco: T.() -> Unit): T = tag.apply(bloco).also { filhos += it }

    operator fun String.unaryPlus() { filhos += this }

    fun render(): String = "<$nome>" + filhos.joinToString("") { if (it is Tag) it.render() else it.toString() } + "</$nome>"
}

class Html : Tag("html") { fun body(bloco: Body.() -> Unit) = filho(Body(), bloco) }
class Body : Tag("body") {
    fun h1(bloco: Tag.() -> Unit) = filho(Tag("h1"), bloco)
    fun ul(bloco: Ul.() -> Unit) = filho(Ul(), bloco)
}
class Ul : Tag("ul") { fun li(texto: String) = filho(Tag("li")) { +texto } }

fun html(bloco: Html.() -> Unit): String = Html().apply(bloco).render()

// ---------------------------------------------------------------------------
// 4) Operador invoke e infix: deixam regras de negócio legíveis.
// ---------------------------------------------------------------------------
class RegraDeFrete(private val gratisAcimaDe: Dinheiro, private val valorFixo: Dinheiro) {
    operator fun invoke(totalCompra: Dinheiro): Dinheiro = if (totalCompra >= gratisAcimaDe) Dinheiro.ZERO else valorFixo
}

infix fun Dinheiro.descontoDe(percentual: Int): Dinheiro =
    Dinheiro((valor * (100 - percentual).toBigDecimal()).divide(BigDecimal(100)))

fun main() {
    val p = pedido {
        cliente = "Ana"
        item("Livro Kotlin", quantidade = 2) { preco = 89.90.reais }
        item("Caneca") { preco = 35.reais }
        entrega {
            cep = "50000-000"
            expressa = true
        }
    }
    println(p)
    println("Total: ${p.total}")

    println(html {
        body {
            h1 { +"Cursos" }
            ul { li("Kotlin"); li("Spring Boot") }
        }
    })

    val frete = RegraDeFrete(gratisAcimaDe = 200.reais, valorFixo = 15.reais)
    println("Frete para ${p.total}: ${frete(p.total)}")
    println("100 com 15% de desconto: ${100.reais descontoDe 15}")

    // DSLs da stdlib que você vai usar no dia a dia:
    println(buildString { append("a"); repeat(3) { append('-') }; append("b") })
    println(buildList { add(1); addAll(listOf(2, 3)); if (size > 2) add(99) })
}
