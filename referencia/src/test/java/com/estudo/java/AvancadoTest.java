package com.estudo.java;

import com.estudo.java.avancado.Concorrencia;
import com.estudo.java.avancado.Generics;
import com.estudo.java.avancado.Generics.Resultado;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.*;

class AvancadoTest {

    @Test
    void pecsCopiaParaSupertipo() {
        List<Object> destino = new ArrayList<>();
        Generics.copiar(List.of(1, 2), destino);
        Generics.copiar(List.of("a"), destino);
        assertThat(destino).containsExactly(1, 2, "a");
    }

    @Test
    void boundedTypes() {
        assertThat(Generics.maior(List.of(3, 9, 2))).isEqualTo(9);
        // LocalDate implementa Comparable<ChronoLocalDate>, e o "? super T" que aceita isso
        assertThat(Generics.maior(List.of(LocalDate.of(2020, 1, 1), LocalDate.of(2024, 1, 1))))
                .isEqualTo(LocalDate.of(2024, 1, 1));
        assertThat(Generics.somar(List.of(1, 2.5, 3L))).isEqualTo(6.5);
    }

    @Test
    void typeTokenEContainerHeterogeneo() {
        assertThat(Generics.filtrarPorTipo(List.of(1, "a", 2, 'c'), Integer.class)).containsExactly(1, 2);
        var ctx = new Generics.Contexto().com(String.class, "usuario").com(Integer.class, 42);
        assertThat(ctx.pegar(Integer.class)).contains(42);
        assertThat(ctx.pegar(Double.class)).isEmpty();
    }

    @Test
    void resultadoSealedGenerico() {
        assertThat(Generics.parse("20").map(n -> n * 2)).isEqualTo(new Resultado.Ok<>(40));
        assertThat(Generics.parse("x").map(n -> n * 2)).isInstanceOf(Resultado.Erro.class);
    }

    @Test
    void longAdderEConcurrentHashMap() {
        assertThat(Concorrencia.contarEmParalelo(100, 1_000)).isEqualTo(100_000);
        assertThat(Concorrencia.contarPalavras(List.of("a", "b", "a", "a"))).containsEntry("a", 3).containsEntry("b", 1);
    }

    @Test
    void semaforoLimitaRecurso() throws Exception {
        assertThat(Concorrencia.maximoSimultaneo(500, 10)).isLessThanOrEqualTo(10);
    }

    @Test
    void lockSemCorrida() {
        var conta = new Concorrencia.Conta();
        try (var exec = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 1_000).forEach(_ -> exec.submit(() -> conta.depositar(10)));
        }
        assertThat(conta.saldo()).isEqualTo(10_000);
    }

    @Test
    void completableFutureTimeoutEAllOf() {
        assertThat(Concorrencia.comTimeout(Duration.ofSeconds(2), Duration.ofMillis(50))).isEqualTo("fallback");
        assertThat(Concorrencia.comTimeout(Duration.ZERO, Duration.ofSeconds(2))).isEqualTo("resposta");
        assertThat(Concorrencia.todas(List.of(1, 2, 3))).containsExactly(1, 4, 9);
    }
}
