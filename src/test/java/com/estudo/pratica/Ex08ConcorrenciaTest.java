package com.estudo.pratica;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.*;

class Ex08ConcorrenciaTest {

    @Test @DisplayName("exemplo: thenCombine + exceptionally")
    void exemplo() {
        assertThat(Ex08Concorrencia.resumo(s -> 10.0, s -> 3, "A1")).isEqualTo("A1: R$ 10.0 (3 un)");
        assertThat(Ex08Concorrencia.resumo(s -> { throw new RuntimeException(); }, s -> 3, "A1")).isEqualTo("A1: indisponivel");
    }

    @Test @DisplayName("8.1 allOf mantendo a ordem")
    @Timeout(5)
    void ex1() {
        var r = Ex08Concorrencia.buscarTodos(List.of(3, 1, 2), id -> {
            try { Thread.sleep(id * 100L); } catch (InterruptedException e) { throw new RuntimeException(e); }
            return "item" + id;
        });
        assertThat(r).containsExactly("item3", "item1", "item2");
    }

    @Test @DisplayName("8.2 completeOnTimeout")
    @Timeout(5)
    void ex2() {
        assertThat(Ex08Concorrencia.comFallback(() -> { Thread.sleep(2000); return "lento"; }, Duration.ofMillis(50))).isEqualTo("fallback");
        assertThat(Ex08Concorrencia.comFallback(() -> "rapido", Duration.ofSeconds(2))).isEqualTo("rapido");
    }

    @Test @DisplayName("8.3 10 mil virtual threads")
    @Timeout(20)
    void ex3() {
        assertThat(Ex08Concorrencia.executarVirtuais(10_000, Duration.ofMillis(100))).isEqualTo(10_000);
    }

    @Test @DisplayName("8.4 Semaphore limita o recurso")
    @Timeout(20)
    void ex4() {
        int pico = Ex08Concorrencia.picoComSemaforo(300, 10);
        assertThat(pico).isBetween(1, 10);
    }

    @Test @DisplayName("8.5 ConcurrentHashMap.merge")
    void ex5() {
        var palavras = IntStream.range(0, 10_000).mapToObj(i -> i % 2 == 0 ? "par" : "impar").toList();
        assertThat(Ex08Concorrencia.contarEmParalelo(palavras)).containsEntry("par", 5000).containsEntry("impar", 5000);
        assertThat(Ex08Concorrencia.contarEmParalelo(Collections.emptyList())).isEmpty();
    }
}
