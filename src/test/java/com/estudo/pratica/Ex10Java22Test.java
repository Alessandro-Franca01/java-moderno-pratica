package com.estudo.pratica;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class Ex10Java22Test {

    @Test @DisplayName("exemplo: strlen via FFM")
    void exemplo() throws Throwable {
        assertThat(Ex10Java22.strlen("Java 22")).isEqualTo(7);
    }

    @Test @DisplayName("10.1 catch com _")
    void ex1() {
        assertThat(Ex10Java22.somarValidos(List.of("1", "x", " 3 ", ""))).isEqualTo(4);
    }

    @Test @DisplayName("10.2 record pattern com _")
    void ex2() {
        assertThat(Ex10Java22.noEixoX(List.of(new Ex10Java22.Ponto(5, 0), new Ex10Java22.Ponto(0, 1), "x", new Ex10Java22.Ponto(-2, 0))))
                .isEqualTo(2);
    }

    @Test @DisplayName("10.3 lambda com _")
    void ex3() {
        assertThat(Ex10Java22.tamanhos(List.of("ab", "ab", "c"))).containsEntry("ab", 2).containsEntry("c", 1).hasSize(2);
    }

    @Test @DisplayName("10.4 FFM: abs da libc")
    void ex4() throws Throwable {
        assertThat(Ex10Java22.absNativo(-42)).isEqualTo(42);
    }

    @Test @DisplayName("10.5 FFM: memoria fora do heap")
    void ex5() {
        assertThat(Ex10Java22.somaDosQuadradosForaDoHeap(10)).isEqualTo(385);
    }
}
