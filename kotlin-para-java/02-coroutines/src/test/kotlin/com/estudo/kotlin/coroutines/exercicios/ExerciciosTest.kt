package com.estudo.kotlin.coroutines.exercicios

import com.estudo.kotlin.coroutines.Pedido
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

@Tag("exercicio")
class ExerciciosTest {

    @Test @DisplayName("2.1 pedidos de todos em paralelo")
    fun ex21() = runTest {
        val pedidos = pedidosDeTodos(listOf(1, 2, 3))
        assertEquals(6, pedidos.size)
        assertEquals(setOf(1L, 2L, 3L), pedidos.map { it.clienteId }.toSet())
        assertEquals(150, currentTime, "deveria levar 150ms (paralelo), não 450ms")
    }

    @Test @DisplayName("2.2 timeout com valor padrão")
    fun ex22() = runTest {
        assertEquals(emptyList(), recomendacoesComLimite(1, 100))
        assertEquals(2, recomendacoesComLimite(1, 300).size)
    }

    @Test @DisplayName("2.3 primeiro que responder vence")
    fun ex23() = runTest {
        val cancelados = mutableListOf<String>()
        val r = primeiroQueResponder { espelho ->
            try {
                delay(if (espelho == "espelho-a") 300 else 100)
                "resposta do $espelho"
            } catch (e: kotlinx.coroutines.CancellationException) {
                cancelados += espelho; throw e
            }
        }
        assertEquals("resposta do espelho-b", r)
        assertEquals(100, currentTime)
        assertEquals(listOf("espelho-a"), cancelados)
    }

    @Test @DisplayName("2.4 flow de quadrados com delay")
    fun ex24() = runTest {
        assertEquals(listOf(1, 4, 9, 16), quadrados(4).toList())
        assertEquals(400, currentTime)
    }

    @Test @DisplayName("2.5 filter/map em Flow")
    fun ex25() = runTest {
        val pedidos = flowOf(Pedido(1, 1, 50.0), Pedido(2, 1, 150.0), Pedido(3, 2, 300.0))
        assertEquals(listOf(2L, 3L), idsAcimaDe(pedidos, 100.0))
    }
}
