package com.estudo.biblioteca

import com.estudo.biblioteca.emprestimo.Emprestimo
import com.estudo.biblioteca.emprestimo.EmprestimoRepository
import com.estudo.biblioteca.emprestimo.EmprestimoService
import com.estudo.biblioteca.erro.RegraDeNegocioException
import com.estudo.biblioteca.livro.Livro
import com.estudo.biblioteca.livro.LivroRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Optional
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/*
 * Teste unitário com MockK. Sem @ExtendWith nem @BeforeEach: as propriedades são
 * criadas a cada teste porque o JUnit instancia a classe de novo para cada método.
 */
class EmprestimoServiceTest {

    private val hoje = LocalDate.of(2026, 12, 8)
    private val emprestimos = mockk<EmprestimoRepository>()
    private val livros = mockk<LivroRepository>()
    private val clock = Clock.fixed(hoje.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC)
    private val service = EmprestimoService(emprestimos, livros, BibliotecaProperties(14, BigDecimal("2.00")), clock)

    private fun livro(titulo: String = "Effective Java") = Livro(titulo, "Autor", "978-0134685991", 2018, id = 1)

    @Test
    fun `empresta livro disponivel`() {
        val livro = livro()
        val salvo = slot<Emprestimo>()
        // PEGADINHA: findByIdOrNull é extension function (método estático), não dá para mockar direto.
        // Mocke o método real da interface que ela chama por baixo: findById -> Optional.
        every { livros.findById(1L) } returns Optional.of(livro)
        every { emprestimos.save(capture(salvo)) } answers { salvo.captured.apply { id = 10 } }

        val resp = service.emprestar(1, "Ana")

        assertEquals(hoje.plusDays(14), resp.dataPrevista)
        assertEquals("Ana", salvo.captured.leitor)
        assertFalse(livro.disponivel)
        verify(exactly = 1) { emprestimos.save(any()) }
    }

    @Test
    fun `nao empresta livro indisponivel`() {
        val livro = livro("Clean Code").apply { marcarEmprestado() }
        every { livros.findById(1L) } returns Optional.of(livro)

        val erro = assertFailsWith<RegraDeNegocioException> { service.emprestar(1, "Ana") }
        assertContains(erro.message!!, "já está emprestado")
    }

    @Test
    fun `devolucao com atraso gera multa`() {
        val livro = livro("Kotlin in Action").apply { marcarEmprestado() }
        val e = Emprestimo.novo(livro, "Bia", hoje.minusDays(20), 14).apply { id = 7 } // previsto há 6 dias
        every { emprestimos.findById(7L) } returns Optional.of(e)

        val resp = service.devolver(7)

        assertEquals(BigDecimal("12.00"), resp.multa)
        assertEquals(6, resp.diasDeAtraso)
        assertTrue(livro.disponivel)
    }
}
