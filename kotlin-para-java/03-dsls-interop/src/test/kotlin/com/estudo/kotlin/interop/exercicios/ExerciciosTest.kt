package com.estudo.kotlin.interop.exercicios

import com.estudo.kotlin.interop.legado.ClienteLegado
import com.estudo.kotlin.interop.legado.SistemaAntigo
import com.estudo.kotlin.interop.reais
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

@Tag("exercicio")
class ExerciciosTest {

    @Test @DisplayName("3.1 função de entrada de uma DSL")
    fun ex31() = assertEquals(
        "nome;idade\nAna;30\nBia;25",
        csv { linha("Ana", "30"); linha("Bia", "25"); cabecalho("nome", "idade") },
    )

    @Test @DisplayName("3.2 operadores em Dinheiro")
    fun ex32() {
        assertEquals(400.reais, totalComBonus(listOf(100.reais, 100.reais), 2))
        assertEquals(550.reais, totalComBonus(listOf(200.reais, 100.reais), 2))
    }

    @Test @DisplayName("3.3 platform type com mapNotNull")
    fun ex33() = assertEquals(listOf("CF-2", "CF-4"), codigosExistentes(SistemaAntigo(), listOf(1, 2, 3, 4)))

    @Test @DisplayName("3.4 getters do Java como propriedades")
    fun ex34() {
        assertEquals("Ana", exibicao(ClienteLegado(1, "Ana", "a@x", null)))
        assertEquals("ANINHA (inativo)", exibicao(ClienteLegado(1, "Ana", "a@x", "Aninha").apply { isAtivo = false }))
    }
}
