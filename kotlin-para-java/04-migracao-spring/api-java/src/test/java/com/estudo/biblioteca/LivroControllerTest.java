package com.estudo.biblioteca;

import com.estudo.biblioteca.erro.RecursoNaoEncontradoException;
import com.estudo.biblioteca.livro.LivroController;
import com.estudo.biblioteca.livro.LivroDtos.LivroRequest;
import com.estudo.biblioteca.livro.LivroDtos.LivroResponse;
import com.estudo.biblioteca.livro.LivroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Fatia web: só o controller + MockMvc, com o service mockado (Mockito). */
@WebMvcTest(LivroController.class)
class LivroControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    LivroService service;

    @Test
    void listaLivros() throws Exception {
        when(service.listar(null)).thenReturn(List.of(new LivroResponse(1L, "Effective Java", "Bloch", "978-0134685991", 2018, true)));

        mvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Effective Java"))
                .andExpect(jsonPath("$[0].disponivel").value(true));
    }

    @Test
    void devolve404ComProblemDetail() throws Exception {
        when(service.buscar(99L)).thenThrow(new RecursoNaoEncontradoException("Livro 99 não encontrado"));

        mvc.perform(get("/livros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Livro 99 não encontrado"));
    }

    @Test
    void validaCorpoDaRequisicao() throws Exception {
        mvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "", "autor": "X", "isbn": "abc", "anoPublicacao": 1000}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.titulo").exists())
                .andExpect(jsonPath("$.campos.isbn").value("ISBN inválido"))
                .andExpect(jsonPath("$.campos.anoPublicacao").exists());

        verify(service, never()).criar(any(LivroRequest.class));
    }
}
