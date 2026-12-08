package com.estudo.kotlin.interop

import com.estudo.kotlin.interop.legado.ClienteLegado
import com.estudo.kotlin.interop.legado.SistemaAntigo

/*
 * C03 - Kotlin consumindo o Java legado
 * ======================================
 * O que muda ao chamar Java a partir do Kotlin:
 *   cliente.getNome() / setNome(x)  -> cliente.nome / cliente.nome = x   (getters/setters viram propriedades)
 *   cliente.isAtivo()               -> cliente.isAtivo                    (prefixo "is" é mantido)
 *   métodos static                  -> SistemaAntigo.versao()
 *   checked exceptions              -> não obrigatórias (use try/runCatching se quiser tratar)
 *   interface funcional Java        -> lambda direto (SAM conversion)
 *   retorno sem anotação            -> platform type String! (você decide: String ou String?)
 *   retorno com @Nullable (JSpecify) -> String? de verdade (o compilador cobra o tratamento)
 *
 * Dica de migração: anote o Java com JSpecify (@NullMarked no pacote/classe + @Nullable)
 * ANTES de migrar. O Spring 7 / Boot 4 já fez isso no framework inteiro.
 */

/** Getters/setters do Java viram propriedades. apelido é String? por causa do @Nullable. */
fun apresentar(cliente: ClienteLegado): String {
    val chamarDe = cliente.apelido ?: cliente.nome // sem ?: aqui, o compilador reclamaria de String?
    return "$chamarDe <${cliente.email}>${if (cliente.isAtivo) "" else " (inativo)"}"
}

/**
 * Platform type: buscarCodigoFiscal devolve String! (sem anotação).
 * Declare o tipo explicitamente como String? para trazer a checagem de volta.
 * Se você escrever "val c: String = ..." compila, mas lança NPE quando vier null.
 */
fun codigoFiscalOuPadrao(sistema: SistemaAntigo, clienteId: Long): String {
    val codigo: String? = sistema.buscarCodigoFiscal(clienteId)
    return codigo ?: "SEM-CF"
}

/** O erro clássico: tratar o platform type como não nulo. */
fun codigoFiscalPerigoso(sistema: SistemaAntigo, clienteId: Long): Int {
    val codigo: String = sistema.buscarCodigoFiscal(clienteId) // compila! mas pode lançar NPE aqui
    return codigo.length
}

/** Checked exception do Java tratada (ou não) do jeito Kotlin. */
fun configuracaoSegura(sistema: SistemaAntigo, chave: String): String =
    runCatching { sistema.lerConfiguracao(chave) }.getOrElse { "padrão (${it.message})" }

/** SAM conversion: a lambda Kotlin vira SistemaAntigo.Notificador. */
fun notificar(sistema: SistemaAntigo, destinos: List<String>): List<String> {
    val enviados = mutableListOf<String>()
    sistema.notificarTodos(destinos) { destino, mensagem -> enviados += "$destino: $mensagem" }
    return enviados
}

/** Coleção mutável vinda do Java: em Kotlin dá para tratar como List (leitura) ou MutableList. */
fun regioesOrdenadas(sistema: SistemaAntigo): List<String> = sistema.listarRegioes().sorted()

fun main() {
    val sistema = SistemaAntigo()
    val c = ClienteLegado(1, "Alessandro", "ale@exemplo.com", null)
    println(apresentar(c))
    c.apelido = "Ale"; c.isAtivo = false
    println(apresentar(c))
    println(codigoFiscalOuPadrao(sistema, 2) + " / " + codigoFiscalOuPadrao(sistema, 3))
    println(runCatching { codigoFiscalPerigoso(sistema, 3) }.exceptionOrNull())
    println(configuracaoSegura(sistema, "url") + " / " + configuracaoSegura(sistema, " "))
    println(notificar(sistema, listOf("ana", "bia")))
    println("${regioesOrdenadas(sistema)} versão ${SistemaAntigo.versao()}")
    println(com.estudo.kotlin.interop.legado.UsoNoJava.demonstrar())
    println(com.estudo.kotlin.interop.legado.UsoNoJava.passarNullParaKotlin())
}
