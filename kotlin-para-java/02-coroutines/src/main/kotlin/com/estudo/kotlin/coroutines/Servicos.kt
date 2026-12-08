package com.estudo.kotlin.coroutines

import kotlinx.coroutines.delay

/*
 * "Serviços remotos" falsos usados em todos os exemplos.
 * delay() suspende a coroutine SEM bloquear a thread (como esperar uma resposta HTTP).
 * Em testes com runTest o delay é virtual: 1 segundo passa instantaneamente.
 */
data class Perfil(val id: Long, val nome: String)
data class Pedido(val id: Long, val clienteId: Long, val total: Double)
data class Painel(val perfil: Perfil, val pedidos: List<Pedido>, val recomendacoes: List<String>)

object ApiFalsa {
    suspend fun buscarPerfil(id: Long): Perfil {
        delay(100)
        return Perfil(id, "Cliente $id")
    }

    suspend fun buscarPedidos(clienteId: Long): List<Pedido> {
        delay(150)
        return listOf(Pedido(1, clienteId, 99.9), Pedido(2, clienteId, 250.0))
    }

    suspend fun buscarRecomendacoes(clienteId: Long): List<String> {
        delay(200)
        return listOf("Livro de Kotlin", "Curso de Spring")
    }

    suspend fun servicoInstavel(tentativa: Int): String {
        delay(50)
        if (tentativa < 3) error("falha temporária na tentativa $tentativa")
        return "ok na tentativa $tentativa"
    }
}
