package com.estudo.reativo

import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.async
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Teste unitário de código suspend: runTest + MockK coEvery. Sem StepVerifier. */
class LivroServiceTest {

    private val repository = mockk<LivroRepository>()
    private val service = LivroService(repository)

    @Test
    fun `buscar inexistente lanca excecao`() = runTest {
        coEvery { repository.findById(42) } returns null
        assertFailsWith<LivroNaoEncontradoException> { service.buscar(42) }
    }

    @Test
    fun `estatisticas rodam as consultas em paralelo`() = runTest {
        // cada consulta "demora" 100ms (tempo virtual); em paralelo o total é 100ms, não 400ms
        coEvery { repository.count() } coAnswers { delay(100); 3 }
        coEvery { repository.countByAvaliacaoIsNull() } coAnswers { delay(100); 1 }
        coEvery { repository.mediaAvaliacoes() } coAnswers { delay(100); BigDecimal("4.333") }
        every { repository.findAll() } returns flowOf(
            Livro(1, "A", "Ana", 2000), Livro(2, "B", "Ana", 2001), Livro(3, "C", "Bia", 2002),
        )

        val e = service.estatisticas()

        assertEquals(Estatisticas(3, 1, BigDecimal("4.33"), 2), e)
        assertEquals(100, currentTime)
    }

    @Test
    fun `criar publica novidade no SharedFlow`() = runTest {
        val req = LivroRequest("Novo", "Autor", 2024)
        coEvery { repository.save(any()) } answers { firstArg<Livro>().copy(id = 99) }

        // SharedFlow sem replay: o coletor precisa estar inscrito ANTES da emissão
        val primeiro = async { service.novidades.first() }
        runCurrent() // deixa o async começar a coletar
        service.criar(req)

        assertEquals(99, primeiro.await().id)
    }
}
