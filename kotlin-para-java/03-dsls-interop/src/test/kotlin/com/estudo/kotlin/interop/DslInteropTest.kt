package com.estudo.kotlin.interop

import com.estudo.kotlin.interop.legado.ClienteLegado
import com.estudo.kotlin.interop.legado.SistemaAntigo
import com.estudo.kotlin.interop.legado.UsoNoJava
import org.junit.jupiter.api.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DslInteropTest {

    @Test
    fun `DSL de pedido monta o objeto e valida`() {
        val p = pedido {
            cliente = "Ana"
            item("Livro", 2) { preco = 50.reais }
            entrega { cep = "50000000"; expressa = true }
        }
        assertEquals(120.reais, p.total)
        assertFailsWith<IllegalArgumentException> { pedido { cliente = "Sem itens" } }
        assertFailsWith<IllegalArgumentException> {
            pedido { cliente = "Ana"; item("X") { preco = 1.reais }; entrega { cep = "123" } }
        }
    }

    @Test
    fun `DSL de HTML com unaryPlus`() {
        val html = html { body { h1 { +"Oi" }; ul { li("a"); li("b") } } }
        assertEquals("<html><body><h1>Oi</h1><ul><li>a</li><li>b</li></ul></body></html>", html)
    }

    @Test
    fun `operadores, invoke e infix`() {
        assertEquals(30.reais, 10.reais + 20.reais)
        assertTrue(30.reais > 20.reais)
        val frete = RegraDeFrete(100.reais, 15.reais)
        assertEquals(Dinheiro.ZERO, frete(150.reais))
        assertEquals(15.reais, frete(50.reais))
        assertEquals("R$ 85,00", (100.reais descontoDe 15).toString())
    }

    @Test
    fun `Kotlin le o Java com nulidade do JSpecify`() {
        val c = ClienteLegado(1, "Alessandro", "a@x.com", null)
        assertEquals("Alessandro <a@x.com>", apresentar(c))
        c.apelido = "Ale"
        c.isAtivo = false
        assertEquals("Ale <a@x.com> (inativo)", apresentar(c))
    }

    @Test
    fun `platform type exige cuidado`() {
        val s = SistemaAntigo()
        assertEquals("CF-2", codigoFiscalOuPadrao(s, 2))
        assertEquals("SEM-CF", codigoFiscalOuPadrao(s, 3))
        assertFailsWith<NullPointerException> { codigoFiscalPerigoso(s, 3) }
    }

    @Test
    fun `checked exception, SAM e static`() {
        val s = SistemaAntigo()
        assertEquals("padrão (chave vazia)", configuracaoSegura(s, " "))
        assertEquals(listOf("ana: Olá ana"), notificar(s, listOf("ana")))
        assertEquals(listOf("NE", "S", "SE"), regioesOrdenadas(s))
        assertEquals("1.0-legado", SistemaAntigo.versao())
    }

    @Test
    fun `Java chamando Kotlin com JvmOverloads, JvmStatic, JvmField e Throws`() {
        val r = UsoNoJava.demonstrar().split(" | ")
        assertEquals(listOf("110.00", "105.00", "2.0-kotlin", "Padrão", "true", "2"), r.take(6))
        assertEquals("2 produtos exportados para arquivo.csv", r[6])
        assertContains(UsoNoJava.passarNullParaKotlin(), "nome")
    }
}
