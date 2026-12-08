package com.estudo.kotlin.fundamentos

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.math.BigDecimal
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Testes das demonstrações. Repare:
 *  - nomes de teste com crases: `frase em português` (só no JVM, ótimo para teste)
 *  - @Nested funciona com "inner class"
 *  - kotlin.test: assertEquals/assertFailsWith (sem AssertJ, mas dá para usar se quiser)
 */
class FundamentosTest {

    @Nested
    inner class Basico {
        @ParameterizedTest(name = "nota {0} -> {1}")
        @CsvSource("10, perfeito", "8, aprovado", "6, reprovado", "11, inválida", "-1, inválida")
        fun `when como expressao`(nota: Int, esperado: String) = assertEquals(esperado, conceito(nota))

        @Test
        fun `try como expressao e sem checked exception`() {
            assertEquals(42, paraInteiro(" 42 "))
            assertEquals(-1, paraInteiro("abc"))
        }

        @Test
        fun `require lanca IllegalArgumentException e check IllegalStateException`() {
            assertFailsWith<IllegalArgumentException> { sacar(100.0, -1.0) }
            assertFailsWith<IllegalStateException> { sacar(10.0, 20.0) }
        }

        @Test
        fun `faixas e raw string`() {
            assertEquals(listOf(0, 2, 4, 6), pares(6))
            assertEquals("3, 2, 1", contagemRegressiva(3))
            assertEquals("Aluno: Ana\nCurso: Kotlin", cartao("Ana", "Kotlin"))
        }

        @Test
        fun `== compara conteudo e === compara referencia`() = assertEquals(true to false, igualdades())
    }

    @Nested
    inner class NullSafety {
        private val semCidade = Cliente("Bia", null, Endereco("Rua", null))

        @Test
        fun `safe call encadeado com elvis`() {
            assertEquals("RECIFE", cidadeEmMaiusculas(Cliente("Ana", null, Endereco("Rua", "Recife"))))
            assertEquals("SEM CIDADE", cidadeEmMaiusculas(semCidade))
            assertEquals("SEM CIDADE", cidadeEmMaiusculas(null))
        }

        @Test
        fun `elvis com throw e com return`() {
            assertFailsWith<IllegalArgumentException> { emailObrigatorio(semCidade) }
            assertEquals("desconhecido", dominioDoEmail(semCidade))
            assertEquals("x.com", dominioDoEmail(semCidade.copy(email = "a@x.com")))
        }

        @Test
        fun `smart cast no when`() {
            assertEquals("texto com 6 caracteres", descrever("kotlin"))
            assertEquals("inteiro, dobro = 42", descrever(21))
            assertEquals("nulo", descrever(null))
        }

        @Test
        fun `lateinit e as-safe`() {
            val s = Servico()
            assertFalse(s.pronto())
            assertFailsWith<UninitializedPropertyAccessException> { s.repositorio.length }
            assertNull(comoTexto(10))
        }
    }

    @Nested
    inner class Classes {
        @Test
        fun `data class tem equals, copy e destructuring`() {
            val p = Produto("Teclado", BigDecimal("100"))
            val promo = p.copy(preco = BigDecimal("80"))
            assertEquals(p, p.copy())
            assertEquals("geral", promo.categoria)
            val (nome, preco) = promo
            assertEquals("Teclado" to BigDecimal("80"), nome to preco)
        }

        @Test
        fun `fabrica no companion e value class valida no init`() {
            assertEquals("ana@exemplo.com", Email.of(" Ana@Exemplo.com ").toString())
            assertNull(Email.of("invalido"))
            assertEquals("123.456.789-01", Cpf("12345678901").formatado())
            assertFailsWith<IllegalArgumentException> { Cpf("123") }
        }

        @Test
        fun `sealed com when exaustivo e guard`() {
            val cem = BigDecimal("100")
            assertEquals(BigDecimal.ZERO, taxa(Pagamento.Pix("x"), cem))
            assertEquals(BigDecimal("5.00"), taxa(Pagamento.Cartao("4111", 3), cem))
            assertEquals(BigDecimal("2.00"), taxa(Pagamento.Cartao("4111", 1), cem))
            assertEquals(BigDecimal("3.50"), taxa(Pagamento.Boleto, cem))
        }

        @Test
        fun `propriedade com setter privado e operador em BigDecimal`() {
            val c = Conta("Ana")
            c.depositar(BigDecimal("10"))
            assertEquals(BigDecimal("10"), c.saldo)
            assertFalse(c.negativa)
        }
    }

    @Nested
    inner class Funcoes {
        @Test
        fun `extension functions e properties`() {
            assertEquals("Alessandro De Franca", "  alessandro   de FRANCA ".capitalizar())
            assertEquals("ADF", "Alessandro de Franca".iniciais)
            assertEquals("", (null as String?).ouVazio())
        }

        @Test
        fun `parametros padrao, closures, infix e reified`() {
            assertEquals("R$ 10,50", formatarMoeda(10.5))
            assertEquals(21, multiplicadorPor(3)(7))
            assertEquals(30.0, 15 porcentoDe 200.0)
            assertEquals(listOf("a", "b"), listOf<Any>(1, "a", 2.0, "b").somenteDoTipo<String>())
        }
    }

    @Nested
    inner class Colecoes {
        @Test
        fun `groupBy e ranking`() {
            assertEquals(BigDecimal("4740.00"), totalPorVendedor(vendas)["Ana"])
            assertEquals(listOf("Ana", "Carla", "Bruno"), rankingVendedores(vendas))
        }

        @Test
        fun `partition, ordenacao composta e fold`() {
            val (grandes, _) = separarGrandes(vendas, BigDecimal("1000"))
            assertEquals(listOf("Notebook", "Cadeira", "Mesa", "Monitor"), grandes)
            assertEquals(listOf("Notebook", "Monitor", "Mouse", "Cadeira", "Mesa", "Luminária"), ordenarPorCategoriaETotal(vendas))
            assertEquals(13, quantidadeTotal(vendas))
        }

        @Test
        fun `sequence lazy e colecoes somente leitura`() {
            assertEquals(listOf(4, 16, 36), primeirosQuadradosPares(3))
            assertEquals(listOf(1, 2, 3, 5), demonstrarImutabilidade())
        }
    }

    @Nested
    inner class ScopeEDelegacao {
        @Test
        fun `apply configura e run calcula`() {
            assertEquals("Vendas (2 colunas, paisagem)", resumo(configurarRelatorio()))
        }

        @Test
        fun `lazy calcula uma vez e observable registra mudancas`() {
            val c = Catalogo()
            repeat(3) { c.itens }
            assertEquals(1, c.carregamentos)
            val p = Pedido().apply { status = "PAGO"; status = "ENVIADO" }
            assertEquals(listOf("NOVO -> PAGO", "PAGO -> ENVIADO"), p.historico)
        }

        @Test
        fun `delegacao de classe repassa o resto`() {
            val l = ListaComContagem<Int>()
            l.add(1); l.add(2); l.remove(1)
            assertEquals(listOf(2), l)
            assertTrue(l.adicoes == 2)
        }
    }
}
