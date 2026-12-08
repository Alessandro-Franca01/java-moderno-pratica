package com.estudo.biblioteca;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Aplicação inteira + Flyway + Postgres 18 no Testcontainers. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(ContainersConfig.class)
class BibliotecaIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void fluxoCompletoDeCadastroEmprestimoEDevolucao() throws Exception {
        mvc.perform(get("/livros").param("autor", "bloch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo": "Refactoring", "autor": "Martin Fowler", "isbn": "978-0134757599", "anoPublicacao": 2018}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber());

        mvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo": "Duplicado", "autor": "X", "isbn": "978-0134757599", "anoPublicacao": 2018}
                        """))
                .andExpect(status().isConflict());

        String emprestimo = mvc.perform(post("/livros/2/emprestimos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"leitor\": \"Ana\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Kotlin in Action"))
                .andReturn().getResponse().getContentAsString();

        mvc.perform(post("/livros/2/emprestimos").contentType(MediaType.APPLICATION_JSON).content("{\"leitor\": \"Bia\"}"))
                .andExpect(status().isConflict());

        String id = emprestimo.replaceAll(".*\"id\":(\\d+).*", "$1");
        mvc.perform(post("/emprestimos/" + id + "/devolucao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.multa").value(0))
                .andExpect(jsonPath("$.dataDevolucao").exists());

        mvc.perform(get("/livros/2")).andExpect(jsonPath("$.disponivel").value(true));
        mvc.perform(get("/emprestimos/atrasados")).andExpect(jsonPath("$", hasSize(0)));
    }
}
