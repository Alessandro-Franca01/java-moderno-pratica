package com.estudo.biblioteca.livro;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** DTOs como records (Java 16+). Na versão Kotlin viram data classes. */
public final class LivroDtos {

    private LivroDtos() {}

    public record LivroRequest(
            @NotBlank String titulo,
            @NotBlank String autor,
            @NotBlank @Pattern(regexp = "^[0-9-]{10,17}$", message = "ISBN inválido") String isbn,
            @Min(1450) @Max(2100) int anoPublicacao) {}

    public record LivroResponse(Long id, String titulo, String autor, String isbn, int anoPublicacao, boolean disponivel) {

        public static LivroResponse de(Livro l) {
            return new LivroResponse(l.getId(), l.getTitulo(), l.getAutor(), l.getIsbn(), l.getAnoPublicacao(), l.isDisponivel());
        }
    }
}
