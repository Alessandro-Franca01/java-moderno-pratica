package com.estudo.kotlin.interop.exercicios

import com.estudo.kotlin.interop.Dinheiro
import com.estudo.kotlin.interop.legado.ClienteLegado
import com.estudo.kotlin.interop.legado.SistemaAntigo
import com.estudo.kotlin.interop.reais

/*
 * EXERCÍCIOS DO MÓDULO 03 - DSLs e interop
 * ========================================
 *     ./gradlew :03-dsls-interop:exercicios            (falham até você resolver)
 *     ./gradlew :03-dsls-interop:exercicios -Psolucoes (gabarito)
 */

// 3.1 ------------------------------------------------------------------------
// JAVA (builder fluente):
//   String csv = new CsvBuilder().cabecalho("nome", "idade").linha("Ana", "30").linha("Bia", "25").build();
// Em Kotlin, o builder abaixo já existe. Escreva a função de entrada "csv" que
// cria o CsvBuilder, aplica o bloco (lambda com receiver) e devolve build().
// Uso: csv { cabecalho("nome", "idade"); linha("Ana", "30") }
class CsvBuilder {
    private val linhas = mutableListOf<String>()
    fun cabecalho(vararg colunas: String) { linhas.add(0, colunas.joinToString(";")) }
    fun linha(vararg valores: String) { linhas += valores.joinToString(";") }
    fun build(): String = linhas.joinToString("\n")
}

fun csv(bloco: CsvBuilder.() -> Unit): String =
    CsvBuilder().apply(bloco).build()

// 3.2 ------------------------------------------------------------------------
// JAVA:
//   BigDecimal total = BigDecimal.ZERO;
//   for (var p : precos) total = total.add(p.multiply(BigDecimal.valueOf(qtd)));
//   if (total.compareTo(new BigDecimal("500")) > 0) total = total.subtract(new BigDecimal("50"));
// Use os operadores de Dinheiro (+, -, *, >) e 50.reais / 500.reais.
fun totalComBonus(precos: List<Dinheiro>, qtd: Int): Dinheiro =
    precos.fold(Dinheiro.ZERO) { acc, p -> acc + p * qtd }.let { if (it > 500.reais) it - 50.reais else it }

// 3.3 ------------------------------------------------------------------------
// SistemaAntigo.buscarCodigoFiscal devolve platform type (pode ser null).
// Devolva os códigos fiscais existentes dos ids informados, ignorando os nulos.
// Dica: mapNotNull e declare/infera como String?.
fun codigosExistentes(sistema: SistemaAntigo, ids: List<Long>): List<String> =
    ids.mapNotNull { sistema.buscarCodigoFiscal(it) }

// 3.4 ------------------------------------------------------------------------
// JAVA:
//   String exib = c.getApelido() != null ? c.getApelido().toUpperCase() : c.getNome();
//   if (!c.isAtivo()) exib += " (inativo)";
// Reescreva com propriedades (apelido, nome, isAtivo) e ?.  / ?:
fun exibicao(c: ClienteLegado): String =
    (c.apelido?.uppercase() ?: c.nome) + if (c.isAtivo) "" else " (inativo)"
