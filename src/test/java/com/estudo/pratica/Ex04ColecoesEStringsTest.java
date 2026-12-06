package com.estudo.pratica;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class Ex04ColecoesEStringsTest {

    @Test @DisplayName("exemplo: view x copia")
    void exemplo() {
        assertThat(Ex04ColecoesEStrings.viewVersusCopia()).containsEntry("view", 3).containsEntry("copia", 2);
    }

    @Test @DisplayName("4.1 lines + strip + isBlank")
    void ex1() {
        var r = Ex04ColecoesEStrings.linhasLimpas("  a \n\n  b\n   ");
        assertThat(r).containsExactly("a", "b");
        assertThatThrownBy(() -> r.add("c")).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test @DisplayName("4.2 repeat")
    void ex2() {
        assertThat(Ex04ColecoesEStrings.caixa("java")).isEqualTo("+------+\n| java |\n+------+");
    }

    @Test @DisplayName("4.3 var + merge")
    void ex3() {
        assertThat(Ex04ColecoesEStrings.frequencia("banana")).containsExactly(entry('a', 3), entry('b', 1), entry('n', 2));
    }

    @Test @DisplayName("4.4 SequencedSet")
    void ex4() {
        assertThat(Ex04ColecoesEStrings.recentes(List.of("a", "b", "a", "c", "d"), 3)).containsExactly("d", "c", "a");
    }

    @Test @DisplayName("4.5 getFirst / getLast")
    void ex5() {
        assertThat(Ex04ColecoesEStrings.pontas(List.of("x", "y", "z"))).isEqualTo("x..z");
        assertThat(Ex04ColecoesEStrings.pontas(new ArrayList<>())).isEmpty();
    }

    @Test @DisplayName("4.6 mapa imutavel")
    void ex6() {
        var r = Ex04ColecoesEStrings.porTamanho(List.of("ab", "c", "de"));
        assertThat(r.get(2)).containsExactly("ab", "de");
        assertThatThrownBy(() -> r.put(9, List.of())).isInstanceOf(UnsupportedOperationException.class);
    }
}
