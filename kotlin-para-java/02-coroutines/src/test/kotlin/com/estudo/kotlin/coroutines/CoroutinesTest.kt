package com.estudo.kotlin.coroutines

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * runTest usa um relógio VIRTUAL: delay(1000) não espera 1 segundo de verdade.
 * Assim dá para testar timeouts e paralelismo de forma determinística, checando currentTime.
 * (Em Java, testar CompletableFuture com tempo exige Awaitility ou sleeps reais.)
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CoroutinesTest {

    @Test
    fun `sequencial soma os tempos e paralelo leva o tempo do mais lento`() = runTest {
        painelSequencial(1)
        assertEquals(450, currentTime)
        val inicio = currentTime
        val painel = painelParalelo(1)
        assertEquals(200, currentTime - inicio)
        assertEquals("Cliente 1", painel.perfil.nome)
    }

    @Test
    fun `cem mil coroutines com delay de 1s terminam em 1s virtual`() = runTest {
        assertEquals(100_000, milhares(100_000))
        assertEquals(1000, currentTime)
    }

    @Test
    fun `launch dentro do escopo termina antes do escopo`() = runTest {
        val log = mutableListOf<String>()
        registrarEventos(listOf("a", "b", "c"), log)
        assertEquals(listOf("c", "b", "a"), log)
    }

    @Test
    fun `withTimeout lanca e withTimeoutOrNull devolve padrao`() = runTest {
        assertFailsWith<TimeoutCancellationException> { perfilComTimeout(1, 50) }
        assertEquals(listOf("mais vendidos"), recomendacoesOuPadrao(1, 50))
        assertEquals(2, recomendacoesOuPadrao(1, 500).size)
    }

    @Test
    fun `retentativa com backoff exponencial`() = runTest {
        val r = comRetentativa(5, esperaInicialMs = 100) { ApiFalsa.servicoInstavel(it) }
        assertEquals("ok na tentativa 3", r)
        // 3 chamadas de 50ms + esperas de 100 e 200ms
        assertEquals(3 * 50 + 100 + 200, currentTime)
    }

    @Test
    fun `coroutineScope cancela as irmas quando uma falha`() = runTest {
        val log = mutableListOf<String>()
        val erro = assertFailsWith<IllegalStateException> { tudoOuNada(log) }
        assertEquals("boom", erro.message)
        assertEquals(listOf("lenta cancelada"), log)
        assertEquals(10, currentTime) // não esperou o delay(1000) da lenta
    }

    @Test
    fun `supervisorScope deixa as outras seguirem`() = runTest {
        assertEquals(listOf("Cliente 1", "Cliente 2"), melhorEsforco(listOf(1, -1, 2)))
    }

    @Test
    fun `finally com NonCancellable roda mesmo apos cancel`() = runTest {
        val log = mutableListOf<String>()
        val job = launch { tarefaComLimpeza(log) }
        advanceTimeBy(100); runCurrent()
        job.cancel(); job.join()
        assertEquals(listOf("limpeza concluída"), log)
    }

    @Test
    fun `cancelamento cooperativo em laco de CPU`() = runBlocking {
        val job = launch(Dispatchers.Default) { contarPrimos(50_000_000) }
        delay(50)
        job.cancel()
        withContext(Dispatchers.Default) { job.join() } // termina rápido graças ao ensureActive
        assertTrue(job.isCancelled)
    }

    @Test
    fun `dispatchers IO e virtual threads com codigo bloqueante`() = runBlocking {
        val inicio = System.currentTimeMillis()
        val r = buscarVariosEmVirtualThreads((1..50).toList())
        assertEquals(50, r.size)
        assertTrue(r.all { it.endsWith("virtual") })
        assertTrue(System.currentTimeMillis() - inicio < 2_000, "50 x 100ms em paralelo")
        assertEquals(20, buscarVarios((1..20).toList()).size)
    }

    @Test
    fun `limitedParallelism limita a concorrencia`() = runBlocking {
        val inicio = System.currentTimeMillis()
        (1..4).map { async(ApenasDuas) { consultaBloqueante(it) } }.awaitAll()
        assertTrue(System.currentTimeMillis() - inicio >= 200, "4 tarefas, 2 por vez, 100ms cada")
    }

    @Test
    fun `ponte com CompletableFuture nos dois sentidos`() = runTest {
        assertEquals("valor vindo do Java", usarFutureJava())
        assertEquals(7, painelParaJava(7).join().perfil.id)
    }

    @Test
    fun `flow frio com operadores e tempo virtual`() = runTest {
        assertEquals(listOf(101.5, 101.0, 102.5), cotacoes("X", 3).toList())
        assertEquals(300, currentTime)
        assertEquals(3, alertasDeAlta("X").toList().size)
    }

    @Test
    fun `retry e catch em flow`() = runTest {
        val log = mutableListOf<String>()
        assertEquals(listOf(1, 1, 1, 2), fluxoComFalha(log).toList())
        assertEquals(2, log.count { it.startsWith("retry") })
    }

    @Test
    fun `StateFlow guarda o estado e SharedFlow faz replay`() = runTest {
        val c = CarrinhoObservavel()
        c.adicionar("livro")
        assertEquals(listOf("livro"), c.itens.first())
        val ev = Eventos()
        ev.publicar("a"); ev.publicar("b"); ev.publicar("c")
        assertEquals("b", ev.fluxo.first()) // replay = 2 guarda os dois últimos
    }

    @Test
    fun `channels, mutex e semaphore`() = runTest {
        assertEquals(30, processarComTrabalhadores(30, 3).values.sum())
        assertEquals(4, chamarComLimite(20, 4))
        assertEquals(listOf("ping 0", "ping 1"), pingPong(2))
    }
}
