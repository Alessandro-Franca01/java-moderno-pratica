package com.estudo.kotlin.fundamentos.exercicios

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Rode com: ./gradlew :01-fundamentos:exercicios  (o "test" normal ignora a tag exercicio). */
@Tag("exercicio")
class ExerciciosTest {

    @Test @DisplayName("1.1 nomeExibicao com ?. e ?:")
    fun ex11() {
        assertEquals("Ale", nomeExibicao("Alessandro", "Ale"))
        assertEquals("Alessandro", nomeExibicao("Alessandro", "  "))
        assertEquals("anônimo", nomeExibicao(null, null))
    }

    @Test @DisplayName("1.2 livroDeCsv devolve Livro? em vez de Optional")
    fun ex12() {
        assertEquals(Livro("Kotlin in Action", "Jemerov", 2017), livroDeCsv(" Kotlin in Action ; Jemerov ; 2017 "))
        assertNull(livroDeCsv("so;dois"))
        assertNull(livroDeCsv("a;b;ano"))
    }

    @Test @DisplayName("1.3 emprestar com copy")
    fun ex13() {
        val livro = Livro("Effective Java", "Bloch", 2018)
        assertEquals(livro.copy(disponivel = false), emprestar(livro))
        assertEquals(true, livro.disponivel) // o original não muda
    }

    @Test @DisplayName("1.4 groupBy com mapeamento e ordenação")
    fun ex14() {
        val livros = listOf(
            Livro("B", "Zé", 2000), Livro("A", "Ana", 2001), Livro("C", "Ana", 2002, disponivel = false), Livro("D", "Ana", 2003),
        )
        val r = titulosDisponiveisPorAutor(livros)
        assertEquals(listOf("Ana", "Zé"), r.keys.toList())
        assertEquals(listOf("A", "D"), r["Ana"])
    }

    @Test @DisplayName("1.5 when com faixas")
    fun ex15() {
        assertEquals(listOf("antigo", "século XX", "anos 2000", "anos 2000", "recente"), listOf(1850, 1999, 2000, 2009, 2010).map(::decada))
    }

    @Test @DisplayName("1.6 extension function contarVogais")
    fun ex16() {
        assertEquals(2, "kotlin".contarVogais())
        assertEquals(7, "AÇÃO é ótima".contarVogais()) // A, Ã, O, é, ó, i, a
    }

    @Test @DisplayName("1.7 when exaustivo em sealed")
    fun ex17() {
        assertEquals(12.0, area(Retangulo(3.0, 4.0)))
        assertEquals(Math.PI, area(Circulo(1.0)), 1e-9)
    }

    @Test @DisplayName("1.8 partition + destructuring")
    fun ex18() = assertEquals("pares=2, impares=3", resumoParImpar(listOf(1, 2, 3, 4, 5)))

    @Test @DisplayName("1.9 apply no lugar do builder")
    fun ex19() {
        val r = novaRequisicaoPost("https://api.exemplo.com")
        assertEquals("https://api.exemplo.com", r.url)
        assertEquals("POST", r.metodo)
        assertEquals("application/json", r.cabecalhos["Accept"])
    }

    @Test @DisplayName("1.10 sumOf com BigDecimal")
    fun ex110() = assertEquals(
        BigDecimal("25.50"),
        totalDoCarrinho(listOf(Item(BigDecimal("10.00"), 2), Item(BigDecimal("5.50"), 1))),
    )
}
