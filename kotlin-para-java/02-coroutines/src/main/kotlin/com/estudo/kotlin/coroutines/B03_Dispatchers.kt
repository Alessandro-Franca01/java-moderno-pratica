package com.estudo.kotlin.coroutines

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.future.await
import kotlinx.coroutines.future.future
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors

/*
 * B03 - Dispatchers, código bloqueante e ponte com o Java
 * ========================================================
 * Dispatcher = em QUAL thread (pool) a coroutine roda.
 *   Dispatchers.Default   -> CPU (nº de núcleos), como ForkJoinPool.commonPool()
 *   Dispatchers.IO        -> chamadas bloqueantes (JDBC, arquivo, SDK antigo), pool elástico (64+)
 *   Dispatchers.Main      -> UI (Android/Swing), não existe no servidor
 *   executor.asCoroutineDispatcher() -> qualquer Executor Java vira dispatcher
 *
 * Coroutines x Virtual Threads (Java 21+)
 *   - Virtual threads resolvem o MESMO problema (muita espera de I/O com pouca thread) sem mudar o
 *     código: o JDBC bloqueante "estaciona" a virtual thread.
 *   - Coroutines trazem além disso: concorrência estruturada estável, cancelamento cooperativo,
 *     Flow (streams assíncronos) e funcionam em Kotlin Multiplatform.
 *   - Dá para combinar: um dispatcher sobre virtual threads para chamar APIs bloqueantes.
 *
 * Ponte com Java:
 *   CompletableFuture<T>.await()       -> consome um future Java dentro de suspend
 *   scope.future { ... }               -> expõe código suspend como CompletableFuture para o Java
 */

/** Simula uma API Java bloqueante (ex.: JDBC, RestTemplate). */
fun consultaBloqueante(id: Int): String {
    Thread.sleep(100)
    return "registro-$id em ${Thread.currentThread().let { if (it.isVirtual) "virtual" else it.name }}"
}

/** Regra: código bloqueante vai para Dispatchers.IO (não trave o Default!). */
suspend fun buscarVarios(ids: List<Int>): List<String> = coroutineScope {
    ids.map { id -> async(Dispatchers.IO) { consultaBloqueante(id) } }.awaitAll()
}

/** Mesmo trabalho em virtual threads: cada bloqueio estaciona a virtual thread, não a do SO. */
val DispatcherVirtual = Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()

suspend fun buscarVariosEmVirtualThreads(ids: List<Int>): List<String> = coroutineScope {
    ids.map { id -> async(DispatcherVirtual) { consultaBloqueante(id) } }.awaitAll()
}

/** withContext troca de dispatcher só para um trecho e volta (como "subscribeOn" pontual). */
suspend fun calcularHash(texto: String): Int = withContext(Dispatchers.Default) {
    (1..100_000).fold(texto.hashCode()) { acc, i -> acc * 31 + i }
}

/** limitedParallelism: no máximo N ao mesmo tempo (como um Semaphore ou pool fixo). */
val ApenasDuas = Dispatchers.IO.limitedParallelism(2)

/** Consumir CompletableFuture de uma biblioteca Java dentro de código suspend. */
suspend fun usarFutureJava(): String {
    val future: CompletableFuture<String> = CompletableFuture.supplyAsync { "valor vindo do Java" }
    return future.await() // suspende em vez de bloquear com join()
}

/** Expor código suspend para quem é Java (ex.: um controller/serviço legado). */
// GlobalScope é "delicado" (sem pai, pode vazar): aqui é proposital e por isso o opt-in explícito.
@OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
fun painelParaJava(clienteId: Long): CompletableFuture<Painel> =
    kotlinx.coroutines.GlobalScope.future { painelParalelo(clienteId) }

fun main() = runBlocking {
    val ids = (1..20).toList()
    var inicio = System.currentTimeMillis()
    println("IO: ${buscarVarios(ids).first()} em ${System.currentTimeMillis() - inicio}ms")
    inicio = System.currentTimeMillis()
    println("Virtual: ${buscarVariosEmVirtualThreads(ids).first()} em ${System.currentTimeMillis() - inicio}ms")
    println("hash: ${calcularHash("kotlin")}")
    println(usarFutureJava())
    println("Java recebeu: ${painelParaJava(7).join().perfil}")
    DispatcherVirtual.close()
}
