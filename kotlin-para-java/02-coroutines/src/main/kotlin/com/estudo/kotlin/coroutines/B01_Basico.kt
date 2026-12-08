package com.estudo.kotlin.coroutines

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.time.measureTimedValue

/*
 * B01 - suspend, launch, async e concorrência estruturada
 * ========================================================
 * Mapa Java -> Kotlin
 *   CompletableFuture.supplyAsync(() -> x)       -> async { x }            (Deferred<T>)
 *   future.join() / get()                         -> deferred.await()       (suspende, não bloqueia)
 *   executor.submit(runnable)                     -> launch { }             (Job)
 *   CompletableFuture.allOf(a, b).join()          -> awaitAll(a, b) / coroutineScope { }
 *   thenCompose / thenCombine (callback hell)     -> código sequencial normal com suspend
 *   Thread.sleep(ms)                               -> delay(ms)             (não bloqueia a thread)
 *   StructuredTaskScope (Java 25, preview)         -> coroutineScope { }    (estável há anos)
 *   public static void main                        -> fun main() = runBlocking { }
 *
 * A ideia central: uma função "suspend" pode PAUSAR sem segurar a thread.
 * Você escreve código sequencial e o compilador transforma em máquina de estados
 * com callbacks (continuations). Veja ComparacaoJava.java para o mesmo fluxo com CompletableFuture.
 *
 * Concorrência estruturada: toda coroutine nasce dentro de um escopo. O escopo só
 * termina quando todas as filhas terminam, e se uma falha, as irmãs são canceladas.
 * Não existe coroutine "solta" vazando (o problema clássico do executor.submit esquecido).
 */

/** Sequencial: 100 + 150 + 200 = ~450ms. Parece código bloqueante, mas não bloqueia a thread. */
suspend fun painelSequencial(clienteId: Long): Painel {
    val perfil = ApiFalsa.buscarPerfil(clienteId)
    val pedidos = ApiFalsa.buscarPedidos(clienteId)
    val recomendacoes = ApiFalsa.buscarRecomendacoes(clienteId)
    return Painel(perfil, pedidos, recomendacoes)
}

/**
 * Paralelo: ~200ms (o tempo da chamada mais lenta).
 * coroutineScope cria um escopo filho: se uma chamada falhar, as outras são canceladas
 * e a exceção sobe normalmente (try/catch funciona como em código síncrono).
 *
 * JAVA:
 *   var perfil = supplyAsync(() -> api.perfil(id));
 *   var pedidos = supplyAsync(() -> api.pedidos(id));
 *   var recs = supplyAsync(() -> api.recomendacoes(id));
 *   return allOf(perfil, pedidos, recs).thenApply(v -> new Painel(perfil.join(), pedidos.join(), recs.join()));
 */
suspend fun painelParalelo(clienteId: Long): Painel = coroutineScope {
    val perfil = async { ApiFalsa.buscarPerfil(clienteId) }
    val pedidos = async { ApiFalsa.buscarPedidos(clienteId) }
    val recomendacoes = async { ApiFalsa.buscarRecomendacoes(clienteId) }
    Painel(perfil.await(), pedidos.await(), recomendacoes.await())
}

/** launch = "dispare e não espere resultado" (devolve Job). O escopo espera mesmo assim. */
suspend fun registrarEventos(eventos: List<String>, log: MutableList<String>) = coroutineScope {
    eventos.forEachIndexed { i, evento ->
        launch {
            delay((eventos.size - i) * 10L) // os últimos terminam primeiro
            synchronized(log) { log += evento }
        }
    }
    // ao sair do coroutineScope, todos os launch já terminaram
}

/**
 * Coroutines são baratas: 100 mil coroutines com delay cabem em poucas threads.
 * (Em Java, o equivalente moderno são virtual threads; veja B03.)
 */
suspend fun milhares(qtd: Int): Int = coroutineScope {
    val tarefas = List(qtd) { i -> async { delay(1000); i } }
    tarefas.awaitAll().size
}

fun main() = runBlocking {
    val (seq, t1) = measureTimedValue { painelSequencial(1) }
    println("sequencial: ${t1.inWholeMilliseconds}ms -> ${seq.perfil.nome}")
    val (par, t2) = measureTimedValue { painelParalelo(1) }
    println("paralelo:   ${t2.inWholeMilliseconds}ms -> ${par.pedidos.size} pedidos, ${par.recomendacoes}")

    val log = mutableListOf<String>()
    registrarEventos(listOf("a", "b", "c"), log)
    println("eventos (ordem de término): $log")

    val (n, t3) = measureTimedValue { milhares(100_000) }
    println("$n coroutines com delay(1s) em ${t3.inWholeMilliseconds}ms")
}
