package com.estudo.biblioteca.erro

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import tools.jackson.databind.DatabindException

// JAVA: dois arquivos com classe + construtor. KOTLIN: uma linha cada, no mesmo arquivo.
class RecursoNaoEncontradoException(mensagem: String) : RuntimeException(mensagem)
class RegraDeNegocioException(mensagem: String) : RuntimeException(mensagem)

@RestControllerAdvice
class ErrosHandler {

    @ExceptionHandler
    fun naoEncontrado(e: RecursoNaoEncontradoException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message ?: "não encontrado")

    @ExceptionHandler
    fun regra(e: RegraDeNegocioException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.message ?: "conflito")

    /** JAVA: LinkedHashMap + forEach + put. KOTLIN: associate. */
    @ExceptionHandler
    fun validacao(e: MethodArgumentNotValidException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Dados inválidos").apply {
            setProperty("campos", e.bindingResult.fieldErrors.associate { it.field to it.defaultMessage })
        }

    /**
     * Só existe na versão Kotlin: com data class de campos não nulos, JSON sem "autor" falha
     * na DESSERIALIZAÇÃO (o Java recebia null e deixava para o @NotBlank). Aqui devolvemos
     * o mesmo formato de erro, dizendo qual campo faltou.
     */
    @ExceptionHandler
    fun corpoInvalido(e: HttpMessageNotReadableException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Dados inválidos").apply {
            val campo = (e.cause as? DatabindException)?.path?.lastOrNull()?.propertyName
            if (campo != null) setProperty("campos", mapOf(campo to "obrigatório"))
        }
}
