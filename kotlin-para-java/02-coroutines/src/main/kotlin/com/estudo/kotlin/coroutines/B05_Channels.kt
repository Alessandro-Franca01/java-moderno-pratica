package com.estudo.kotlin.coroutines

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.produce
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.CoroutineScope

/*
 * B05 - Channels, Mutex e Semaphore
 * ==================================
 * Mapa Java -> Kotlin
 *   BlockingQueue.put/take              -> channel.send/receive   (suspende em vez de bloquear)
 *   ArrayBlockingQueue(10)              -> Channel(capacity = 10)
 *   synchronized / ReentrantLock        -> Mutex().withLock { }   (não bloqueia a thread)
 *   java.util.concurrent.Semaphore      -> kotlinx.coroutines.sync.Semaphore + withPermit
 *
 * Channel é "quente" e entre coroutines (produtor/consumidor). Flow é frio e para pipelines.
 * Na dúvida para dados em sequência, prefira Flow; use Channel para comunicação entre tarefas.
 */

/** Produtor: produce cria um ReceiveChannel e fecha sozinho ao terminar (API ainda marcada como experimental). */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
fun CoroutineScope.produzirPedidos(qtd: Int): ReceiveChannel<Int> = produce(capacity = 5) {
    for (i in 1..qtd) send(i)
}

/**
 * Fan-out: N trabalhadores consumindo o mesmo canal (cada item vai para um só).
 * JAVA: ExecutorService com N threads fazendo queue.take() em loop.
 */
suspend fun processarComTrabalhadores(qtdPedidos: Int, trabalhadores: Int): Map<Int, Int> = coroutineScope {
    val canal = produzirPedidos(qtdPedidos)
    val porTrabalhador = mutableMapOf<Int, Int>()
    val mutex = Mutex()
    List(trabalhadores) { t ->
        launch {
            for (pedido in canal) { // itera até o canal fechar
                delay(10)
                mutex.withLock { porTrabalhador.merge(t, 1, Int::plus) }
            }
        }
    }.forEach { it.join() }
    porTrabalhador
}

/** Semaphore: limitar chamadas simultâneas a um serviço externo (rate limit local). */
suspend fun chamarComLimite(qtd: Int, maxSimultaneas: Int): Int = coroutineScope {
    val semaforo = Semaphore(maxSimultaneas)
    var emAndamento = 0
    var pico = 0
    val mutex = Mutex()
    List(qtd) {
        launch {
            semaforo.withPermit {
                mutex.withLock { emAndamento++; pico = maxOf(pico, emAndamento) }
                delay(50)
                mutex.withLock { emAndamento-- }
            }
        }
    }.forEach { it.join() }
    pico
}

/** Canal "rendezvous" (capacidade 0): send espera o receive, como SynchronousQueue. */
suspend fun pingPong(rodadas: Int): List<String> = coroutineScope {
    val canal = Channel<String>()
    val recebidos = mutableListOf<String>()
    launch { repeat(rodadas) { canal.send("ping $it") }; canal.close() }
    for (msg in canal) recebidos += msg
    recebidos
}

fun main() = runBlocking {
    println("por trabalhador: ${processarComTrabalhadores(30, 3)}")
    println("pico de chamadas simultâneas: ${chamarComLimite(20, 4)}")
    println(pingPong(3))
}
