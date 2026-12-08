package com.estudo.biblioteca

import com.estudo.biblioteca.erro.RecursoNaoEncontradoException
import com.estudo.biblioteca.livro.LivroController
import com.estudo.biblioteca.livro.LivroResponse
import com.estudo.biblioteca.livro.LivroService
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

/*
 * JAVA -> KOTLIN nos testes:
 *   @MockitoBean                      -> @MockkBean (springmockk)
 *   when(x.f()).thenReturn(y)         -> every { x.f() } returns y
 *   verify(x, never()).f(any())       -> verify(exactly = 0) { x.f(any()) }
 *   mvc.perform(get(..)).andExpect(status().isOk()).andExpect(jsonPath(..).value(..))
 *                                      -> mvc.get(..).andExpect { status { isOk() }; jsonPath(..) { value(..) } }
 *   @Autowired MockMvc mvc;            -> construtor com @Autowired (val imutável, sem lateinit)
 */
@WebMvcTest(LivroController::class)
class LivroControllerTest(@Autowired val mvc: MockMvc) {

    @MockkBean
    lateinit var service: LivroService

    @Test
    fun `lista livros`() {
        every { service.listar(null) } returns listOf(LivroResponse(1, "Effective Java", "Bloch", "978-0134685991", 2018, true))

        mvc.get("/livros").andExpect {
            status { isOk() }
            jsonPath("$[0].titulo") { value("Effective Java") }
            jsonPath("$[0].disponivel") { value(true) }
        }
    }

    @Test
    fun `devolve 404 com ProblemDetail`() {
        every { service.buscar(99) } throws RecursoNaoEncontradoException("Livro 99 não encontrado")

        mvc.get("/livros/99").andExpect {
            status { isNotFound() }
            jsonPath("$.detail") { value("Livro 99 não encontrado") }
        }
    }

    @Test
    fun `valida o corpo da requisicao`() {
        mvc.post("/livros") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"titulo": "", "autor": "X", "isbn": "abc", "anoPublicacao": 1000}"""
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.titulo") { exists() }
            jsonPath("$.campos.isbn") { value("ISBN inválido") }
            jsonPath("$.campos.anoPublicacao") { exists() }
        }

        verify(exactly = 0) { service.criar(any()) }
    }

    @Test
    fun `campo obrigatorio ausente vira 400 e nao NullPointerException`() {
        // Diferença real da migração: "autor" é String (não nulo) na data class. O jackson-module-kotlin
        // recusa o JSON sem autor na desserialização, antes mesmo do Bean Validation.
        mvc.post("/livros") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"titulo": "Sem autor", "isbn": "978-0000000000", "anoPublicacao": 2020}"""
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.autor") { value("obrigatório") } // ver ErrosHandler.corpoInvalido
        }
    }
}
