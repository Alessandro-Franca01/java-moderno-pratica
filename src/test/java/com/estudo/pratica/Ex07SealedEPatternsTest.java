package com.estudo.pratica;

import com.estudo.pratica.Ex07SealedEPatterns.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class Ex07SealedEPatternsTest {

    @Test @DisplayName("exemplo: area com switch exaustivo")
    void exemplo() {
        assertThat(Ex07SealedEPatterns.area(new Retangulo(2, 3))).isEqualTo(6.0);
        assertThat(Ex07SealedEPatterns.area(new Triangulo(4, 3))).isEqualTo(6.0);
    }

    @Test @DisplayName("7.1 record patterns + when")
    void ex1() {
        assertThat(Ex07SealedEPatterns.descrever(new Retangulo(2, 2))).isEqualTo("quadrado 2.0");
        assertThat(Ex07SealedEPatterns.descrever(new Retangulo(2, 3))).isEqualTo("retangulo 2.0x3.0");
        assertThat(Ex07SealedEPatterns.descrever(new Circulo(11))).isEqualTo("circulo grande");
        assertThat(Ex07SealedEPatterns.descrever(new Circulo(1))).isEqualTo("circulo");
        assertThat(Ex07SealedEPatterns.descrever(new Triangulo(1, 1))).isEqualTo("triangulo");
    }

    @Test @DisplayName("7.2 switch sobre Object com null")
    void ex2() {
        assertThat(Ex07SealedEPatterns.formatar(null)).isEqualTo("nulo");
        assertThat(Ex07SealedEPatterns.formatar(5)).isEqualTo("positivo");
        assertThat(Ex07SealedEPatterns.formatar(-5)).isEqualTo("inteiro");
        assertThat(Ex07SealedEPatterns.formatar("")).isEqualTo("texto vazio");
        assertThat(Ex07SealedEPatterns.formatar("oi")).isEqualTo("texto: oi");
        assertThat(Ex07SealedEPatterns.formatar(List.of(1, 2))).isEqualTo("lista com 2");
        assertThat(Ex07SealedEPatterns.formatar(2.5)).isEqualTo("Double");
    }

    @Test @DisplayName("7.3 avaliar arvore")
    void ex3() {
        Expr e = new Soma(new Num(2), new Mult(new Num(3), new Num(4)));
        assertThat(Ex07SealedEPatterns.avaliar(e)).isEqualTo(14);
        assertThat(Ex07SealedEPatterns.avaliar(new Neg(e))).isEqualTo(-14);
    }

    @Test @DisplayName("7.4 patterns aninhados")
    void ex4() {
        var x = new Num(7);
        assertThat(Ex07SealedEPatterns.simplificar(new Neg(new Neg(x)))).isEqualTo(x);
        assertThat(Ex07SealedEPatterns.simplificar(new Mult(x, new Num(1)))).isEqualTo(x);
        assertThat(Ex07SealedEPatterns.simplificar(new Mult(new Soma(x, new Num(3)), new Num(0)))).isEqualTo(new Num(0));
        assertThat(Ex07SealedEPatterns.simplificar(new Soma(new Num(0), new Mult(new Num(1), x)))).isEqualTo(x);
    }
}
