package com.estudo.biblioteca

import org.hamcrest.Matchers.hasSize
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.readValue

/** Mesmo cenário do teste Java, agora com a DSL Kotlin do MockMvc. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(ContainersConfig::class)
class BibliotecaIntegrationTest(
    @Autowired val mvc: MockMvc,
    @Autowired val json: JsonMapper,
) {

    private fun postJson(url: String, corpo: String) = mvc.post(url) {
        contentType = MediaType.APPLICATION_JSON
        content = corpo
    }

    @Test
    fun `fluxo completo de cadastro, emprestimo e devolucao`() {
        mvc.get("/livros") { param("autor", "bloch") }.andExpect { jsonPath("$", hasSize<Any>(1)) }

        postJson("/livros", """{"titulo": "Refactoring", "autor": "Martin Fowler", "isbn": "978-0134757599", "anoPublicacao": 2018}""")
            .andExpect {
                status { isCreated() }
                header { exists("Location") }
            }

        postJson("/livros", """{"titulo": "Duplicado", "autor": "X", "isbn": "978-0134757599", "anoPublicacao": 2018}""")
            .andExpect { status { isConflict() } }

        val corpo = postJson("/livros/2/emprestimos", """{"leitor": "Ana"}""")
            .andExpect {
                status { isCreated() }
                jsonPath("$.titulo") { value("Kotlin in Action") }
            }.andReturn().response.contentAsString

        postJson("/livros/2/emprestimos", """{"leitor": "Bia"}""").andExpect { status { isConflict() } }

        // readValue<T>() é inline reified do jackson-module-kotlin (sem TypeReference)
        val id = json.readValue<Map<String, Any>>(corpo)["id"]
        mvc.post("/emprestimos/$id/devolucao").andExpect {
            status { isOk() }
            jsonPath("$.multa") { value(0) }
            jsonPath("$.dataDevolucao") { exists() }
        }

        mvc.get("/livros/2").andExpect { jsonPath("$.disponivel") { value(true) } }
        mvc.get("/emprestimos/atrasados").andExpect { jsonPath("$", hasSize<Any>(0)) }
    }
}
