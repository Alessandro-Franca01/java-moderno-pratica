package com.estudo.kotlin.coroutines

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.retry
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking

/*
 * B04 - Flow: o Stream assíncrono (e o "Flux" do Kotlin)
 * =======================================================
 * Flow<T> é uma sequência de valores emitidos ao longo do tempo, com suspend em cada etapa.
 *
 * Mapa Java -> Kotlin
 *   Stream<T> (síncrono, puxado)                -> Sequence<T>
 *   Flux<T> (Reactor) / Publisher<T>            -> Flow<T>      (frio: só roda quando coletado)
 *   flux.map/filter/take                        -> flow.map/filter/take (operadores suspend)
 *   flux.subscribe(...)                         -> flow.collect { }     (suspende até acabar)
 *   publishOn/subscribeOn                       -> flowOn(dispatcher)
 *   onErrorResume / retry                       -> catch { } / retry(n)
 *   scan                                        -> runningFold / scan
 *   Sinks.many().replay().latest() / BehaviorSubject -> StateFlow (sempre tem valor atual)
 *   Sinks.many().multicast()                     -> SharedFlow (eventos, vários coletores)
 *
 * No Spring WebFlux (módulo 05), um controller pode devolver Flow<T> direto.
 */

/** Flow frio: o bloco só executa quando alguém coleta, e executa de novo a cada coleta. */
fun cotacoes(ativo: String, quantidade: Int): Flow<Double> = flow {
    var preco = 100.0
    repeat(quantidade) { i ->
        delay(100) // espera o próximo "tick" sem bloquear
        preco += if (i % 2 == 0) 1.5 else -0.5
        emit(preco)
    }
}

/** Pipeline de operadores (todos aceitam lambdas suspend). */
fun alertasDeAlta(ativo: String): Flow<String> = cotacoes(ativo, 10)
    .runningFold(Double.NaN to 0.0) { (_, anterior), atual -> anterior to atual } // pares (anterior, atual)
    .filter { (anterior, atual) -> anterior != 0.0 && atual > anterior }
    .map { (_, atual) -> "$ativo subiu para %.1f".format(atual) }
    .take(3)

/** flowOn: a produção roda em outro dispatcher; o coletor continua no dele. */
fun linhasDeArquivo(linhas: List<String>): Flow<String> = flow {
    linhas.forEach { emit(it) } // imagine leitura bloqueante de arquivo aqui
}.flowOn(Dispatchers.IO)

/** Tratamento de erro declarativo: retry e catch (o catch só vê erros de cima dele). */
fun fluxoComFalha(log: MutableList<String>): Flow<Int> {
    var execucao = 0
    return flow {
        execucao++
        emit(1)
        if (execucao < 3) error("falha na execução $execucao")
        emit(2)
    }.onEach { log += "emitiu $it" }
        .retry(5) { e -> log += "retry: ${e.message}"; true }
        .catch { emit(-1) }
}

/**
 * StateFlow: estado observável (sempre tem um valor; coletor novo recebe o atual).
 * Ótimo para "status do pedido", "carrinho", contadores.
 */
class CarrinhoObservavel {
    private val _itens = MutableStateFlow<List<String>>(emptyList())
    val itens: StateFlow<List<String>> = _itens.asStateFlow() // exposição somente-leitura

    fun adicionar(item: String) = _itens.update { it + item } // update é atômico (CAS)
}

/** SharedFlow: barramento de eventos (sem valor inicial; vários assinantes). */
class Eventos {
    private val _fluxo = MutableSharedFlow<String>(replay = 2)
    val fluxo: SharedFlow<String> = _fluxo.asSharedFlow()
    suspend fun publicar(evento: String) = _fluxo.emit(evento)
}

fun main() = runBlocking {
    cotacoes("PETR4", 4).collect { println("tick: $it") }
    println(alertasDeAlta("VALE3").toList())
    println(linhasDeArquivo(listOf("a", "b")).map { it.uppercase() }.toList())
    val log = mutableListOf<String>()
    println("${fluxoComFalha(log).toList()} | $log")

    val carrinho = CarrinhoObservavel()
    carrinho.adicionar("livro"); carrinho.adicionar("caneta")
    println("estado atual: ${carrinho.itens.value}")
}
