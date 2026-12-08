package com.estudo.biblioteca.livro;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade JPA com Lombok: getters/setters gerados e construtor vazio protegido para o Hibernate.
 * Na versão Kotlin, o Lombok some: propriedades "var" + plugin.jpa (construtor sem argumentos).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String autor;
    private String isbn;
    private int anoPublicacao;
    private boolean disponivel = true;

    public Livro(String titulo, String autor, String isbn, int anoPublicacao) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.anoPublicacao = anoPublicacao;
    }

    public void marcarEmprestado() {
        if (!disponivel) throw new IllegalStateException("livro já emprestado");
        this.disponivel = false;
    }

    public void marcarDevolvido() {
        this.disponivel = true;
    }
}
