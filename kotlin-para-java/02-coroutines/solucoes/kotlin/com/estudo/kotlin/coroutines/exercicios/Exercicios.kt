package com.estudo.kotlin.coroutines.exercicios

import com.estudo.kotlin.coroutines.ApiFalsa
import com.estudo.kotlin.coroutines.Pedido
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.withTimeoutOrNull

/*
 * EXERCÍCIOS DO MÓDULO 02 - de CompletableFuture para coroutines
 * ===============================================================
 *     ./gradlew :02-coroutines:exercicios            (falham até você resolver)
 *     ./gradlew :02-coroutines:exercicios -Psolucoes (gabarito)
 * Os testes usam runTest (tempo virtual) e verificam também QUANTO TEMPO levou,
 * então fazer em sequência o que deveria ser paralelo reprova o teste.
 */

// 2.1 ------------------------------------------------------------------------
// JAVA:
//   List<CompletableFuture<List<Pedido>>> fs = ids.stream().map(id -> supplyAsync(() -> api.pedidos(id))).toList();
//   return fs.stream().map(CompletableFuture::join).flatMap(List::stream).toList();
// Busque os pedidos de todos os clientes EM PARALELO e junte numa lista só.
suspend fun pedidosDeTodos(ids: List<Long>): List<Pedido> =
    coroutineScope {
        ids.map { id -> async { ApiFalsa.buscarPedidos(id) } }.awaitAll().flatten()
    }

// 2.2 ------------------------------------------------------------------------
// JAVA:
//   return supplyAsync(() -> api.recomendacoes(id)).completeOnTimeout(List.of(), limite, MILLISECONDS).join();
// Devolva as recomendações ou lista vazia se passar de limiteMs.
suspend fun recomendacoesComLimite(id: Long, limiteMs: Long): List<String> =
    withTimeoutOrNull(limiteMs) { ApiFalsa.buscarRecomendacoes(id) } ?: emptyList()

// 2.3 ------------------------------------------------------------------------
// JAVA: o "primeiro que responder" com CompletableFuture.anyOf(a, b).
// Aqui: chame buscar(espelho) para os dois espelhos em paralelo e devolva o resultado
// de quem terminar PRIMEIRO, cancelando o outro.
// Dica: select { a.onAwait { it }; b.onAwait { it } } e depois cancele, ou use
// coroutineScope + async + o primeiro que completar. Uma solução simples:
//   val a = async { ... }; val b = async { ... }; select { ... }.also { a.cancel(); b.cancel() }
suspend fun primeiroQueResponder(buscar: suspend (String) -> String): String =
    coroutineScope {
        val a = async { buscar("espelho-a") }
        val b = async { buscar("espelho-b") }
        kotlinx.coroutines.selects.select {
            a.onAwait { it }
            b.onAwait { it }
        }.also { a.cancel(); b.cancel() }
    }

// 2.4 ------------------------------------------------------------------------
// JAVA (Reactor):
//   Flux.range(1, n).delayElements(Duration.ofMillis(100)).map(i -> i * i);
// Crie um Flow que emite os quadrados de 1 até n, com delay(100) antes de cada emissão.
fun quadrados(n: Int): Flow<Int> =
    flow {
        for (i in 1..n) {
            delay(100)
            emit(i * i)
        }
    }

// 2.5 ------------------------------------------------------------------------
// JAVA (Reactor): pedidos.filter(p -> p.total() > minimo).map(Pedido::id).collectList().block();
// Usando operadores de Flow, devolva os ids dos pedidos com total > minimo.
suspend fun idsAcimaDe(pedidos: Flow<Pedido>, minimo: Double): List<Long> =
    pedidos.filter { it.total > minimo }.map { it.id }.toList()
