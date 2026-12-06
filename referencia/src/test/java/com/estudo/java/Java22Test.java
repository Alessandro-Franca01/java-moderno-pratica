package com.estudo.java;

import com.estudo.java.java22.Java22;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class Java22Test {

    @Test
    void variaveisSemNome() {
        assertThat(Java22.contarValidos(List.of("1", "x", "3"))).isEqualTo(2);
        assertThat(Java22.tamanhoPorChave(List.of("ab", "ab", "c"))).containsEntry("ab", 2).hasSize(2);
        assertThat(Java22.noEixoY(new Java22.Ponto(0, 9))).isTrue();
        assertThat(Java22.noEixoY(new Java22.Ponto(1, 9))).isFalse();
    }

    @Test
    void ffmChamaFuncaoC() throws Throwable {
        assertThat(Java22.strlenNativo("Java 22")).isEqualTo(7);
        assertThat(Java22.strlenNativo("ção")).isEqualTo(5); // bytes UTF-8, nao caracteres
    }

    @Test
    void ffmMemoriaForaDoHeap() {
        assertThat(Java22.somaForaDoHeap(100)).isEqualTo(5050);
    }
}
