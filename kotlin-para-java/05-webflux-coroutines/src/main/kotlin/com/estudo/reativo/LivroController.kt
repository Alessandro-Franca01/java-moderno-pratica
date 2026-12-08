package com.estudo.reativo

import jakarta.validation.Valid
import kotlinx.coroutines.flow.Flow
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/*
 * Controller anotado no WebFlux com coroutines.
 *
 *   JAVA (Reactor)                                    | KOTLIN (coroutines)
 *   Flux<Livro> listar()                              | fun listar(): Flow<Livro>
 *   Mono<Livro> buscar(Long id)                       | suspend fun buscar(id: Long): Livro
 *   Mono<Void> remover(Long id)                       | suspend fun remover(id: Long)
 *   .flatMap(...).switchIfEmpty(...).onErrorMap(...)  | código sequencial + try/catch + ?:
 *   StepVerifier nos testes                           | runTest / WebTestClient
 *
 * Dica: o Spring MVC (módulo 04) também aceita suspend fun e Flow desde o Spring 5.3,
 * mas é no WebFlux (event loop Netty) que você ganha o modelo não bloqueante de ponta a ponta.
 */
@RestController
@RequestMapping("/livros")
class LivroController(private val service: LivroService) {

    @GetMapping
    fun listar(@RequestParam autor: String?): Flow<Livro> = service.listar(autor)

    @GetMapping("/{id}")
    suspend fun buscar(@PathVariable id: Long): Livro = service.buscar(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun criar(@Valid @RequestBody req: LivroRequest): Livro = service.criar(req)

    @PutMapping("/{id}")
    suspend fun atualizar(@PathVariable id: Long, @Valid @RequestBody req: LivroRequest) = service.atualizar(id, req)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun remover(@PathVariable id: Long) = service.remover(id)

    @GetMapping("/estatisticas")
    suspend fun estatisticas(): Estatisticas = service.estatisticas()

    /** Server-Sent Events: cada livro criado é empurrado para os clientes conectados. */
    @GetMapping("/novidades", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun novidades(): Flow<Livro> = service.novidades

    @ExceptionHandler
    fun naoEncontrado(e: LivroNaoEncontradoException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message ?: "")
}
