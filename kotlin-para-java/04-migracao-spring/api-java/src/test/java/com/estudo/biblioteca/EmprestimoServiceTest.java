package com.estudo.biblioteca;

import com.estudo.biblioteca.emprestimo.Emprestimo;
import com.estudo.biblioteca.emprestimo.EmprestimoRepository;
import com.estudo.biblioteca.emprestimo.EmprestimoService;
import com.estudo.biblioteca.erro.RegraDeNegocioException;
import com.estudo.biblioteca.livro.Livro;
import com.estudo.biblioteca.livro.LivroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.*;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Teste unitário puro (sem Spring) com Mockito e relógio fixo. */
@ExtendWith(MockitoExtension.class)
class EmprestimoServiceTest {

    static final LocalDate HOJE = LocalDate.of(2026, 12, 8);

    @Mock EmprestimoRepository emprestimos;
    @Mock LivroRepository livros;

    EmprestimoService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(HOJE.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new EmprestimoService(emprestimos, livros, new BibliotecaProperties(14, new BigDecimal("2.00")), clock);
    }

    @Test
    void emprestaLivroDisponivel() {
        Livro livro = new Livro("Effective Java", "Bloch", "978-0134685991", 2018);
        when(livros.findById(1L)).thenReturn(Optional.of(livro));
        when(emprestimos.save(any(Emprestimo.class))).thenAnswer(inv -> inv.getArgument(0));

        var resp = service.emprestar(1L, "Ana");

        assertEquals(HOJE.plusDays(14), resp.dataPrevista());
        assertFalse(livro.isDisponivel());
    }

    @Test
    void naoEmprestaLivroIndisponivel() {
        Livro livro = new Livro("Clean Code", "Martin", "978-0132350884", 2008);
        livro.marcarEmprestado();
        when(livros.findById(1L)).thenReturn(Optional.of(livro));

        var erro = assertThrows(RegraDeNegocioException.class, () -> service.emprestar(1L, "Ana"));
        assertTrue(erro.getMessage().contains("já está emprestado"));
    }

    @Test
    void devolucaoComAtrasoGeraMulta() {
        Livro livro = new Livro("Kotlin in Action", "Jemerov", "978-1617293290", 2017);
        livro.marcarEmprestado();
        Emprestimo e = new Emprestimo(livro, "Bia", HOJE.minusDays(20), 14); // previsto há 6 dias
        when(emprestimos.findById(7L)).thenReturn(Optional.of(e));

        var resp = service.devolver(7L);

        assertEquals(new BigDecimal("12.00"), resp.multa());
        assertEquals(6, resp.diasDeAtraso());
        assertTrue(livro.isDisponivel());
    }
}
