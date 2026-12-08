package com.estudo.kotlin.fundamentos

import java.math.BigDecimal

/*
 * A05 - Coleções: Streams sem stream()
 * =====================================
 * Em Kotlin as operações funcionais estão direto na coleção (eager) e as
 * coleções têm interface somente-leitura (List) separada da mutável (MutableList).
 *
 * Mapa Java Streams -> Kotlin
 *   List.of(...) / new ArrayList<>()                  -> listOf(...) / mutableListOf()
 *   list.stream().filter(p).map(f).toList()          -> list.filter(p).map(f)
 *   Collectors.groupingBy(f)                          -> groupBy(f)
 *   Collectors.toMap(k, v)                            -> associate { k to v } / associateBy(k)
 *   Collectors.partitioningBy(p)                      -> partition(p)  (devolve Pair)
 *   Collectors.joining(", ")                          -> joinToString(", ")
 *   reduce(identity, op)                              -> fold(inicial, op)
 *   mapToInt(...).sum()                               -> sumOf { ... }
 *   max(Comparator.comparing(f))                      -> maxByOrNull(f)
 *   sorted(comparing(a).thenComparing(b).reversed()) -> sortedWith(compareBy({a},{b})) / sortedByDescending
 *   flatMap(l -> l.stream())                          -> flatMap { it } / flatten()
 *   Stream lazy                                        -> asSequence() (lazy, para cadeias grandes)
 *   map.getOrDefault(k, d)                            -> map[k] ?: d / getOrElse
 *   map.computeIfAbsent(k, f)                         -> getOrPut(k) { ... }
 */

data class Venda(val vendedor: String, val produto: String, val categoria: String, val valor: BigDecimal, val quantidade: Int)

val vendas = listOf(
    Venda("Ana", "Notebook", "eletronicos", BigDecimal("4500.00"), 1),
    Venda("Ana", "Mouse", "eletronicos", BigDecimal("80.00"), 3),
    Venda("Bruno", "Cadeira", "moveis", BigDecimal("900.00"), 2),
    Venda("Bruno", "Mesa", "moveis", BigDecimal("1200.00"), 1),
    Venda("Carla", "Monitor", "eletronicos", BigDecimal("1300.00"), 2),
    Venda("Carla", "Luminária", "moveis", BigDecimal("150.00"), 4),
)

/** Total de uma venda: extension property para deixar as consultas legíveis. */
val Venda.total: BigDecimal get() = valor * quantidade.toBigDecimal()

/**
 * Total por vendedor.
 * JAVA:
 *   vendas.stream().collect(Collectors.groupingBy(Venda::vendedor,
 *       Collectors.reducing(BigDecimal.ZERO, v -> v.valor().multiply(BigDecimal.valueOf(v.quantidade())), BigDecimal::add)));
 */
fun totalPorVendedor(lista: List<Venda>): Map<String, BigDecimal> =
    lista.groupBy { it.vendedor }.mapValues { (_, vs) -> vs.sumOf { it.total } }

/** Ranking de vendedores pelo total, do maior para o menor. */
fun rankingVendedores(lista: List<Venda>): List<String> =
    totalPorVendedor(lista).entries.sortedByDescending { it.value }.map { it.key }

/** partition devolve Pair(passou, nãoPassou); destructuring deixa claro. */
fun separarGrandes(lista: List<Venda>, limite: BigDecimal): Pair<List<String>, List<String>> {
    val (grandes, pequenas) = lista.partition { it.total >= limite }
    return grandes.map { it.produto } to pequenas.map { it.produto }
}

/** associateBy: Map de chave para o próprio elemento (último vence em chave repetida). */
fun indicePorProduto(lista: List<Venda>): Map<String, Venda> = lista.associateBy { it.produto }

/** Ordenação composta: categoria crescente, depois total decrescente. */
fun ordenarPorCategoriaETotal(lista: List<Venda>): List<String> =
    lista.sortedWith(compareBy<Venda> { it.categoria }.thenByDescending { it.total }).map { it.produto }

/** fold = reduce com valor inicial (e tipo de saída pode ser diferente). */
fun quantidadeTotal(lista: List<Venda>): Int = lista.fold(0) { acc, v -> acc + v.quantidade }

/**
 * Sequence = Stream lazy. Útil em cadeias longas: processa elemento a elemento
 * e para cedo com take/first. A List é eager: cada etapa cria uma lista nova.
 */
fun primeirosQuadradosPares(n: Int): List<Int> =
    generateSequence(1) { it + 1 }  // infinita, como Stream.iterate
        .map { it * it }
        .filter { it % 2 == 0 }
        .take(n)
        .toList()

/** getOrPut = computeIfAbsent. */
fun agruparManual(lista: List<Venda>): Map<String, List<String>> {
    val mapa = mutableMapOf<String, MutableList<String>>()
    for (v in lista) mapa.getOrPut(v.categoria) { mutableListOf() } += v.produto
    return mapa
}

/** Coleções somente-leitura x mutáveis: a List do Kotlin não tem add(). */
fun demonstrarImutabilidade(): List<Int> {
    val leitura: List<Int> = listOf(1, 2, 3)
    // leitura.add(4)  // não compila
    val mutavel = leitura.toMutableList()
    mutavel += 4
    return leitura + 5 // operador + cria uma lista nova
}

/** Operações úteis que não existem (ou são verbosas) em Streams. */
fun extras(): Map<String, Any> = mapOf(
    "chunked" to (1..7).chunked(3),
    "windowed" to (1..5).windowed(3),
    "zip" to listOf("a", "b", "c").zip(listOf(1, 2, 3)),
    "distinctBy" to vendas.distinctBy { it.categoria }.map { it.produto },
    "firstOrNull" to (vendas.firstOrNull { it.valor > BigDecimal("10000") }?.produto ?: "nenhuma"),
    "count" to vendas.count { it.categoria == "moveis" },
)

fun main() {
    println("Total por vendedor: ${totalPorVendedor(vendas)}")
    println("Ranking: ${rankingVendedores(vendas)}")
    println("Grandes/pequenas: ${separarGrandes(vendas, BigDecimal("1000"))}")
    println("Índice Mouse: ${indicePorProduto(vendas)["Mouse"]}")
    println("Ordenadas: ${ordenarPorCategoriaETotal(vendas)}")
    println("Quantidade total: ${quantidadeTotal(vendas)}")
    println("Quadrados pares: ${primeirosQuadradosPares(5)}")
    println("Agrupar manual: ${agruparManual(vendas)}")
    println("Imutabilidade: ${demonstrarImutabilidade()}")
    extras().forEach { (k, v) -> println("$k -> $v") }
}
