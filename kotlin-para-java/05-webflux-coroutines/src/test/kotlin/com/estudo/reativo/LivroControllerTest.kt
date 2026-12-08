package com.estudo.reativo

import com.ninjasquad.springmockk.MockkBean
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import kotlinx.coroutines.flow.flowOf
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBodyList
import java.math.BigDecimal

/*
 * MockK com suspend: coEvery / coVerify (no lugar de every / verify).
 * JAVA (Mockito + Reactor): when(service.buscar(1L)).thenReturn(Mono.just(livro));
 */
@WebFluxTest(LivroController::class)
@Import(Rotas::class)
class LivroControllerTest(@Autowired val client: WebTestClient) {

    @MockkBean
    lateinit var service: LivroService

    private val livro = Livro(1, "Kotlin in Action", "Jemerov", 2017, BigDecimal("4.6"))

    @Test
    fun `suspend fun no controller`() {
        coEvery { service.buscar(1) } returns livro

        client.get().uri("/livros/1").exchange()
            .expectStatus().isOk
            .expectBody().jsonPath("$.titulo").isEqualTo("Kotlin in Action")
    }

    @Test
    fun `excecao vira 404`() {
        coEvery { service.buscar(9) } throws LivroNaoEncontradoException(9)

        client.get().uri("/livros/9").exchange()
            .expectStatus().isNotFound
            .expectBody().jsonPath("$.detail").isEqualTo("Livro 9 não encontrado")
    }

    @Test
    fun `Flow no retorno vira array JSON`() {
        every { service.listar(null) } returns flowOf(livro, livro.copy(id = 2, titulo = "Outro"))

        client.get().uri("/livros").exchange()
            .expectStatus().isOk
            .expectBodyList<Livro>().hasSize(2) // expectBodyList<T>() = extension reified (sem ParameterizedTypeReference)
    }

    @Test
    fun `validacao com suspend e corpo invalido`() {
        client.post().uri("/livros").contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"titulo": "", "autor": "X", "anoPublicacao": 2000, "avaliacao": 9.9}""")
            .exchange()
            .expectStatus().isBadRequest

        coVerify(exactly = 0) { service.criar(any()) }
    }

    @Test
    fun `rota funcional coRouter com filtro no Flow`() {
        every { service.listar(null) } returns flowOf(livro, livro.copy(id = 2, avaliacao = BigDecimal("3.0")), livro.copy(id = 3, avaliacao = null))

        client.get().uri("/v2/livros?minAvaliacao=4.5").accept(MediaType.APPLICATION_JSON).exchange()
            .expectStatus().isOk
            .expectBody().jsonPath("$.length()").isEqualTo(1)

        client.get().uri("/v2/livros/abc").accept(MediaType.APPLICATION_JSON).exchange().expectStatus().isBadRequest
    }
}
