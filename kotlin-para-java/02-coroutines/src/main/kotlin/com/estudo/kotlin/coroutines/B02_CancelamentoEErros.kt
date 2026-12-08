package com.estudo.kotlin.coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.coroutineContext

/*
 * B02 - Cancelamento, timeout e erros
 * ====================================
 * Mapa Java -> Kotlin
 *   future.cancel(true) + Thread.interrupted()   -> job.cancel() + ensureActive()/isActive
 *   future.orTimeout(1, SECONDS)                  -> withTimeout(1.seconds) { }
 *   future.completeOnTimeout(padrao, ...)         -> withTimeoutOrNull(...) ?: padrao
 *   exceptionally / handle                        -> try/catch comum em volta do await/suspend
 *   finally { close() }                           -> finally (com NonCancellable se precisar suspender)
 *
 * Regras de ouro:
 * 1) Cancelamento é COOPERATIVO: funções da biblioteca (delay, await, withContext...) checam
 *    sozinhas; laço de CPU precisa chamar ensureActive() ou yield().
 * 2) Nunca engula CancellationException (catch (e: Exception) pega ela!). Relance.
 * 3) coroutineScope: falha de uma filha cancela todas. supervisorScope: filhas independentes.
 */

/** Timeout que lança: TimeoutCancellationException. */
suspend fun perfilComTimeout(id: Long, limiteMs: Long): Perfil =
    withTimeout(limiteMs) { ApiFalsa.buscarPerfil(id) }

/** Timeout com valor padrão (como completeOnTimeout do Java). */
suspend fun recomendacoesOuPadrao(id: Long, limiteMs: Long): List<String> =
    withTimeoutOrNull(limiteMs) { ApiFalsa.buscarRecomendacoes(id) } ?: listOf("mais vendidos")

/** Laço de CPU cooperativo: sem ensureActive, o cancel não teria efeito até o fim do laço. */
suspend fun contarPrimos(ate: Int): Int {
    var total = 0
    for (n in 2..ate) {
        if (n % 1000 == 0) coroutineContext.ensureActive()
        if ((2..<n).takeWhile { it * it <= n }.none { n % it == 0 }) total++
    }
    return total
}

/**
 * Retentativa com backoff: só um laço com try/catch e delay, sem biblioteca.
 * JAVA: algo como Resilience4j Retry ou um loop com Thread.sleep (bloqueando a thread).
 */
suspend fun <T> comRetentativa(tentativas: Int, esperaInicialMs: Long = 100, bloco: suspend (Int) -> T): T {
    var espera = esperaInicialMs
    repeat(tentativas - 1) { i ->
        try {
            return bloco(i + 1)
        } catch (e: CancellationException) {
            throw e // regra 2: cancelamento não é erro, deixe subir
        } catch (e: Exception) {
            delay(espera)
            espera *= 2
        }
    }
    return bloco(tentativas) // última tentativa: se falhar, a exceção sobe
}

/** coroutineScope: uma falha cancela as irmãs e a exceção chega a quem chamou. */
suspend fun tudoOuNada(log: MutableList<String>): String = coroutineScope {
    val lenta = async {
        try {
            delay(1_000); "lenta"
        } finally {
            log += "lenta cancelada"
        }
    }
    val quebrada = async<String> { delay(10); error("boom") }
    lenta.await() + quebrada.await()
}

/** supervisorScope: cada filha falha sozinha; colhemos o que deu certo. */
suspend fun melhorEsforco(ids: List<Long>): List<String> = supervisorScope {
    ids.map { id ->
        async {
            if (id < 0) error("id inválido $id")
            ApiFalsa.buscarPerfil(id).nome
        }
    }.mapNotNull { d -> runCatching { d.await() }.getOrNull() }
}

/** finally que precisa suspender (ex.: avisar outro serviço) depois de cancelado. */
suspend fun tarefaComLimpeza(log: MutableList<String>) {
    try {
        delay(10_000)
    } finally {
        withContext(NonCancellable) {
            delay(10) // sem NonCancellable, este delay lançaria CancellationException
            log += "limpeza concluída"
        }
    }
}

// GlobalScope é "delicado" (sem pai, pode vazar): aqui é proposital e por isso o opt-in explícito.
@OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
fun main() = runBlocking {
    println(runCatching { perfilComTimeout(1, 50) }.exceptionOrNull()?.javaClass?.simpleName)
    println(recomendacoesOuPadrao(1, 50))
    println(comRetentativa(5) { tentativa -> ApiFalsa.servicoInstavel(tentativa) })

    val log = mutableListOf<String>()
    println(runCatching { tudoOuNada(log) }.exceptionOrNull()?.message + " | " + log)
    println(melhorEsforco(listOf(1, -1, 2)))

    val job = launch { tarefaComLimpeza(log) }
    delay(20); job.cancel(); job.join()
    println(log)

    val handler = CoroutineExceptionHandler { _, e -> println("handler pegou: ${e.message}") }
    // CoroutineExceptionHandler só vale para launch "raiz" (sem pai esperando o resultado)
    kotlinx.coroutines.GlobalScope.launch(handler) { error("erro em launch solto") }.join()
}
