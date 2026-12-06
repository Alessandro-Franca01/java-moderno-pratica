package com.estudo.pratica;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class Ex09GenericsTest {

    @Test @DisplayName("exemplo: ? extends Number")
    void exemplo() {
        assertThat(Ex09Generics.somar(List.of(1, 2.5, 3L))).isEqualTo(6.5);
    }

    @Test @DisplayName("9.1 PECS")
    void ex1() {
        List<Number> numeros = new ArrayList<>();
        List<Object> objetos = new ArrayList<>();
        Ex09Generics.copiar(List.of(1, 2), numeros);
        Ex09Generics.<Integer>copiar(List.of(3), objetos);
        assertThat(numeros).containsExactly(1, 2);
        assertThat(objetos).containsExactly(3);
    }

    @Test @DisplayName("9.2 bound recursivo")
    void ex2() {
        assertThat(Ex09Generics.maior(List.of(3, 9, 2))).isEqualTo(9);
        assertThat(Ex09Generics.maior(List.of("pera", "uva", "abacaxi"))).isEqualTo("uva");
        assertThat(Ex09Generics.maior(List.of(LocalDate.of(2020, 1, 1), LocalDate.of(2024, 1, 1)))).isEqualTo(LocalDate.of(2024, 1, 1));
    }

    @Test @DisplayName("9.3 type token")
    void ex3() {
        List<Integer> r = Ex09Generics.filtrar(List.of(1, "a", 2, 'c'), Integer.class);
        assertThat(r).containsExactly(1, 2);
    }

    @Test @DisplayName("9.4 metodo generico com dois tipos")
    void ex4() {
        assertThat(Ex09Generics.agrupar(List.of("ana", "carlos", "bia"), String::length))
                .containsExactly(entry(3, List.of("ana", "bia")), entry(6, List.of("carlos")));
    }

    @Test @DisplayName("9.5 Pilha generica")
    void ex5() {
        var p = new Ex09Generics.Pilha<Number>();
        p.empilharTodos(List.of(1, 2));      // List<Integer> numa Pilha<Number>
        p.empilhar(3.5);
        assertThat(p.tamanho()).isEqualTo(3);
        assertThat(p.desempilhar()).contains(3.5);
        assertThat(p.desempilhar()).contains(2);
        p.desempilhar();
        assertThat(p.desempilhar()).isEmpty();
    }
}
