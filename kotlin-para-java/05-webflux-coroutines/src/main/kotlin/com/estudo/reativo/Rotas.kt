package com.estudo.reativo

import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.server.bodyAndAwait
import org.springframework.web.reactive.function.server.bodyValueAndAwait
import org.springframework.web.reactive.function.server.buildAndAwait
import org.springframework.web.reactive.function.server.coRouter
import org.springframework.web.reactive.function.server.queryParamOrNull

/*
 * Endpoints FUNCIONAIS com a DSL coRouter (alternativa aos @RestController).
 * É uma DSL Kotlin de verdade (módulo 03): lambdas com receiver, operadores e invoke.
 *
 * JAVA (Reactor):
 *   @Bean RouterFunction<ServerResponse> rotas(LivroService s) {
 *       return route().path("/v2/livros", b -> b
 *           .GET("/{id}", req -> s.buscar(Long.valueOf(req.pathVariable("id")))
 *                 .flatMap(l -> ok().bodyValue(l)).switchIfEmpty(notFound().build()))
 *           ...).build();
 *   }
 */
@Configuration
class Rotas {

    @Bean
    fun rotasV2(service: LivroService) = coRouter {
        "/v2/livros".nest {
            accept(MediaType.APPLICATION_JSON).nest {
                GET("") { req ->
                    // filtro opcional ?minAvaliacao=4.5 aplicado no Flow
                    val minimo = req.queryParamOrNull("minAvaliacao")?.toBigDecimalOrNull()
                    val livros = service.listar(null)
                        .filter { minimo == null || (it.avaliacao != null && it.avaliacao >= minimo) }
                        .map { mapOf("titulo" to it.titulo, "avaliacao" to it.avaliacao) }
                    ok().bodyAndAwait(livros)
                }
                GET("/{id}") { req ->
                    val id = req.pathVariable("id").toLongOrNull() ?: return@GET badRequest().buildAndAwait()
                    try {
                        ok().bodyValueAndAwait(service.buscar(id))
                    } catch (e: LivroNaoEncontradoException) {
                        notFound().buildAndAwait()
                    }
                }
            }
        }
    }
}
