package com.estudo.pratica;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.*;

class Ex01LambdasTest {

    @Test @DisplayName("exemplo: filtrar e transformar")
    void exemplo() {
        assertThat(Ex01Lambdas.filtrarETransformar(List.of("ab", "java", "lambda"), s -> s.length() > 3, String::toUpperCase))
                .containsExactly("JAVA", "LAMBDA");
    }

    @Test @DisplayName("1.1 Predicate composto")
    void ex1() {
        var p = Ex01Lambdas.naoVazioEComecaCom('j');
        assertThat(p.test("Java")).isTrue();
        assertThat(p.test("java")).isTrue();
        assertThat(p.test("kotlin")).isFalse();
        assertThat(p.test("   ")).isFalse();
    }

    @Test @DisplayName("1.2 Function.andThen")
    void ex2() {
        assertThat(Ex01Lambdas.slug().apply("  Ola Mundo Java ")).isEqualTo("ola-mundo-java");
    }

    @Test @DisplayName("1.3 BiFunction")
    void ex3() {
        assertThat(Ex01Lambdas.desconto().apply(200.0, 10.0)).isEqualTo(180.0);
    }

    @Test @DisplayName("1.4 interface funcional propria")
    void ex4() {
        assertThat(Ex01Lambdas.repetir(x -> x * 2, 3).aplicar(1)).isEqualTo(8);
        assertThat(Ex01Lambdas.repetir(x -> x + 1, 0).aplicar(5)).isEqualTo(5);
    }

    @Test @DisplayName("1.5 Supplier e preguicoso")
    void ex5() {
        var chamadas = new AtomicInteger();
        assertThat(Ex01Lambdas.valorOuCalcula("cache", () -> { chamadas.incrementAndGet(); return "novo"; })).isEqualTo("cache");
        assertThat(chamadas).hasValue(0);
        assertThat(Ex01Lambdas.valorOuCalcula(null, () -> { chamadas.incrementAndGet(); return "novo"; })).isEqualTo("novo");
        assertThat(chamadas).hasValue(1);
    }
}
