package com.estudo.pratica;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class Ex02StreamsTest {

    final List<Pedido> pedidos = Pedido.amostra();

    @Test @DisplayName("exemplo: total por cliente")
    void exemplo() {
        assertThat(Ex02Streams.totalPorCliente(pedidos))
                .containsExactly(entry("ana", 1070.0), entry("bruno", 2800.0), entry("carla", 45.5));
    }

    @Test @DisplayName("2.1 filter, map, distinct, sorted")
    void ex1() {
        assertThat(Ex02Streams.clientesComPedidoAcimaDe(pedidos, 140)).containsExactly("ana", "bruno");
        assertThat(Ex02Streams.clientesComPedidoAcimaDe(pedidos, 10_000)).isEmpty();
    }

    @Test @DisplayName("2.2 groupingBy + counting")
    void ex2() {
        assertThat(Ex02Streams.quantidadePorCategoria(pedidos))
                .containsExactly(entry("casa", 2L), entry("eletronicos", 2L), entry("livros", 2L));
    }

    @Test @DisplayName("2.3 groupingBy + mapping")
    void ex3() {
        var r = Ex02Streams.categoriasPorCliente(pedidos);
        assertThat(r.get("ana")).containsExactly("casa", "eletronicos", "livros");
        assertThat(r.get("carla")).containsExactly("livros");
    }

    @Test @DisplayName("2.4 max sobre entrySet")
    void ex4() {
        assertThat(Ex02Streams.melhorCliente(pedidos)).contains("bruno");
        assertThat(Ex02Streams.melhorCliente(List.of())).isEmpty();
    }

    @Test @DisplayName("2.5 sorted reversed + limit")
    void ex5() {
        assertThat(Ex02Streams.topN(pedidos, 2)).containsExactly("2:2500.0", "3:800.0");
    }

    @Test @DisplayName("2.6 flatMap")
    void ex6() {
        assertThat(Ex02Streams.palavras(List.of("Java e bom", "java  e rapido"))).containsExactly("bom", "e", "java", "rapido");
    }

    @Test @DisplayName("2.7 partitioningBy + summingDouble")
    void ex7() {
        assertThat(Ex02Streams.somaBaratosECaros(pedidos)).containsEntry(true, 315.5).containsEntry(false, 3600.0);
    }

    @Test @DisplayName("2.8 iterate + takeWhile")
    void ex8() {
        assertThat(Ex02Streams.fibonacciAte(20)).containsExactly(0L, 1L, 1L, 2L, 3L, 5L, 8L, 13L);
    }
}
