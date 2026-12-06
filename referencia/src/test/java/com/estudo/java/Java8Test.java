package com.estudo.java;

import com.estudo.java.java08.Java8;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class Java8Test {

    final List<Pedido> pedidos = Pedido.amostra();

    @Test
    void lambdasEDefaultMethodsCompoem() {
        assertThat(Java8.precoFinal(100)).isEqualTo(85.0);
    }

    @Test
    void functionAndThenComMethodReference() {
        assertThat(Java8.clientesVip(pedidos)).containsExactly("ANA", "BRUNO");
    }

    @Test
    void groupingBySomaPorCategoria() {
        assertThat(Java8.totalPorCategoria(pedidos))
                .containsExactly(entry("casa", 450.0), entry("eletronicos", 3300.0), entry("livros", 165.5));
    }

    @Test
    void partitioningByTemSempreAsDuasChaves() {
        assertThat(Java8.acimaDe(pedidos, 1_000_000)).containsEntry(true, 0L).containsEntry(false, 6L);
    }

    @Test
    void flatMapReduceEToMapComMerge() {
        assertThat(Java8.palavrasUnicas(List.of("Java e bom", "java e rapido")))
                .containsExactly("bom", "e", "java", "rapido");
        assertThat(Java8.total(pedidos)).isEqualTo(3915.5);
        assertThat(Java8.maiorPedidoPorCliente(pedidos)).containsEntry("ana", 800.0);
        assertThat(Java8.estatisticas(pedidos).getMax()).isEqualTo(2500.0);
    }

    @Test
    void optionalEncadeiaSemNullCheck() {
        assertThat(Java8.categoriaDoPedido(pedidos, 2)).isEqualTo("ELETRONICOS");
        assertThat(Java8.categoriaDoPedido(pedidos, 99)).isEqualTo("DESCONHECIDA");
    }

    @Test
    void javaTime() {
        Map<String, Object> d = Java8.datas();
        assertThat(d.get("vencimento")).hasToString("2026-02-28");
        assertThat(d.get("dias")).isEqualTo(58L);
        assertThat(d.get("duracao")).isEqualTo("PT2H15M");
        assertThat(d.get("utc")).isEqualTo("2026-12-06T21:00:00Z");
    }

    @Test
    void completableFutureCombinaETrataErro() {
        assertThat(Java8.resumoAssincrono(7).join()).isEqualTo("cliente-7 tem saldo 70.0");
        assertThat(Java8.resumoAssincrono(-1).join()).isEqualTo("erro: id invalido");
    }
}
