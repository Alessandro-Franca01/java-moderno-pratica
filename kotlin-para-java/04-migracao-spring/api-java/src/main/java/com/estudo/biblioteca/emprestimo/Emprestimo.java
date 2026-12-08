package com.estudo.biblioteca.emprestimo;

import com.estudo.biblioteca.livro.Livro;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Emprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Livro livro;

    private String leitor;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevista;
    private LocalDate dataDevolucao; // null enquanto não devolvido (nada no tipo avisa!)
    private BigDecimal multa;        // idem

    public Emprestimo(Livro livro, String leitor, LocalDate hoje, int prazoDias) {
        this.livro = livro;
        this.leitor = leitor;
        this.dataEmprestimo = hoje;
        this.dataPrevista = hoje.plusDays(prazoDias);
    }

    public boolean isAberto() {
        return dataDevolucao == null;
    }

    public long diasDeAtraso(LocalDate referencia) {
        return Math.max(0, ChronoUnit.DAYS.between(dataPrevista, referencia));
    }

    public void devolver(LocalDate hoje, BigDecimal multaPorDia) {
        if (!isAberto()) throw new IllegalStateException("empréstimo já devolvido");
        this.dataDevolucao = hoje;
        long atraso = diasDeAtraso(hoje);
        this.multa = atraso > 0 ? multaPorDia.multiply(BigDecimal.valueOf(atraso)) : BigDecimal.ZERO;
        livro.marcarDevolvido();
    }
}
