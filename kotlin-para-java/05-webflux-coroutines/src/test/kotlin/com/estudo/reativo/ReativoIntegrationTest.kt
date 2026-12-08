package com.estudo.reativo

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBody
import org.testcontainers.postgresql.PostgreSQLContainer

@TestConfiguration(proxyBeanMethods = false)
class ContainersConfig {
    @Bean
    @ServiceConnection
    fun postgres() = PostgreSQLContainer("postgres:18")
}

/** Netty + R2DBC + Postgres 18 de verdade, sem nenhuma thread bloqueada no caminho. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@Import(ContainersConfig::class)
class ReativoIntegrationTest(@Autowired val client: WebTestClient) {

    @Test
    fun `CRUD e estatisticas com R2DBC`() {
        client.get().uri("/livros?autor=kotlin").exchange().expectStatus().isOk

        val criado = client.post().uri("/livros").contentType(MediaType.APPLICATION_JSON)
            .bodyValue(LivroRequest("Spring Boot em Kotlin", "Equipe", 2026, "4.9".toBigDecimal()))
            .exchange()
            .expectStatus().isCreated
            .expectBody<Livro>().returnResult().responseBody!!

        client.get().uri("/livros/${criado.id}").exchange()
            .expectStatus().isOk
            .expectBody().jsonPath("$.titulo").isEqualTo("Spring Boot em Kotlin")

        client.get().uri("/livros/estatisticas").exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.total").isEqualTo(6)
            .jsonPath("$.semAvaliacao").isEqualTo(1)

        client.get().uri("/v2/livros?minAvaliacao=4.7").accept(MediaType.APPLICATION_JSON).exchange()
            .expectStatus().isOk
            .expectBody().jsonPath("$.length()").isEqualTo(3)

        client.delete().uri("/livros/${criado.id}").exchange().expectStatus().isNoContent
        client.get().uri("/livros/${criado.id}").exchange().expectStatus().isNotFound
    }
}
