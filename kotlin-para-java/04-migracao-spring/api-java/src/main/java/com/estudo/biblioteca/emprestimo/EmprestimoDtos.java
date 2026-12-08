package com.estudo.biblioteca.emprestimo;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class EmprestimoDtos {

    private EmprestimoDtos() {}

    public record EmprestimoRequest(@NotBlank String leitor) {}

    public record EmprestimoResponse(
            Long id, Long livroId, String titulo, String leitor,
            LocalDate dataEmprestimo, LocalDate dataPrevista,
            LocalDate dataDevolucao, BigDecimal multa, long diasDeAtraso) {

        public static EmprestimoResponse de(Emprestimo e, LocalDate hoje) {
            LocalDate referencia = e.getDataDevolucao() != null ? e.getDataDevolucao() : hoje;
            return new EmprestimoResponse(e.getId(), e.getLivro().getId(), e.getLivro().getTitulo(), e.getLeitor(),
                    e.getDataEmprestimo(), e.getDataPrevista(), e.getDataDevolucao(), e.getMulta(),
                    e.diasDeAtraso(referencia));
        }
    }
}
