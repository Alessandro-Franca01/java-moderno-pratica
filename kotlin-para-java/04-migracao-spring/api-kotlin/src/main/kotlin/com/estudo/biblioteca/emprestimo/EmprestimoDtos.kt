package com.estudo.biblioteca.emprestimo

import jakarta.validation.constraints.NotBlank
import java.math.BigDecimal
import java.time.LocalDate

data class EmprestimoRequest(@NotBlank val leitor: String)

data class EmprestimoResponse(
    val id: Long,
    val livroId: Long,
    val titulo: String,
    val leitor: String,
    val dataEmprestimo: LocalDate,
    val dataPrevista: LocalDate,
    val dataDevolucao: LocalDate?,   // nulidade documentada no próprio contrato
    val multa: BigDecimal?,
    val diasDeAtraso: Long,
)

/** JAVA: e.getDataDevolucao() != null ? e.getDataDevolucao() : hoje   KOTLIN: dataDevolucao ?: hoje */
fun Emprestimo.paraResponse(hoje: LocalDate) = EmprestimoResponse(
    id = id!!,
    livroId = livro.id!!,
    titulo = livro.titulo,
    leitor = leitor,
    dataEmprestimo = dataEmprestimo,
    dataPrevista = dataPrevista,
    dataDevolucao = dataDevolucao,
    multa = multa,
    diasDeAtraso = diasDeAtraso(dataDevolucao ?: hoje),
)
