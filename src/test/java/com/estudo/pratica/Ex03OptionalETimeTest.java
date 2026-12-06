package com.estudo.pratica;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

class Ex03OptionalETimeTest {

    final List<Pedido> pedidos = Pedido.amostra();

    @Test @DisplayName("exemplo: Optional encadeado")
    void exemplo() {
        var cadastro = Map.of("ana", Map.of("cidade", "Recife"), "bia", Map.<String, String>of());
        assertThat(Ex03OptionalETime.cidadeDoCliente(cadastro, "ana")).isEqualTo("Recife");
        assertThat(Ex03OptionalETime.cidadeDoCliente(cadastro, "bia")).isEqualTo("sem cidade");
        assertThat(Ex03OptionalETime.cidadeDoCliente(cadastro, "zeca")).isEqualTo("sem cidade");
    }

    @Test @DisplayName("3.1 findFirst + map")
    void ex1() {
        assertThat(Ex03OptionalETime.primeiroPedidoComDesconto(pedidos, "bruno")).contains(2250.0);
        assertThat(Ex03OptionalETime.primeiroPedidoComDesconto(pedidos, "zeca")).isEmpty();
    }

    @Test @DisplayName("3.2 orElseThrow")
    void ex2() {
        assertThat(Ex03OptionalETime.pedidoOuErro(pedidos, 3).cliente()).isEqualTo("ana");
        assertThatThrownBy(() -> Ex03OptionalETime.pedidoOuErro(pedidos, 99))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("pedido 99 nao existe");
    }

    @Test @DisplayName("3.3 Optional.or")
    void ex3() {
        assertThat(Ex03OptionalETime.porta(Optional.of("9000"), Optional.of("7000"))).isEqualTo("9000");
        assertThat(Ex03OptionalETime.porta(Optional.empty(), Optional.of("7000"))).isEqualTo("7000");
        assertThat(Ex03OptionalETime.porta(Optional.empty(), Optional.empty())).isEqualTo("8080");
    }

    @Test @DisplayName("3.4 Period")
    void ex4() {
        assertThat(Ex03OptionalETime.idade(LocalDate.of(1990, 12, 7), LocalDate.of(2026, 12, 6))).isEqualTo(35);
        assertThat(Ex03OptionalETime.idade(LocalDate.of(1990, 12, 6), LocalDate.of(2026, 12, 6))).isEqualTo(36);
    }

    @Test @DisplayName("3.5 vencimento util")
    void ex5() {
        // 2026-12-04 e sexta. +1 = sabado -> segunda 07/12. +3 = segunda.
        assertThat(Ex03OptionalETime.vencimento(LocalDate.of(2026, 12, 4), 1)).isEqualTo(LocalDate.of(2026, 12, 7));
        assertThat(Ex03OptionalETime.vencimento(LocalDate.of(2026, 12, 4), 2)).isEqualTo(LocalDate.of(2026, 12, 7));
        assertThat(Ex03OptionalETime.vencimento(LocalDate.of(2026, 12, 4), 5)).isEqualTo(LocalDate.of(2026, 12, 9));
    }

    @Test @DisplayName("3.6 fuso para UTC")
    void ex6() {
        assertThat(Ex03OptionalETime.paraUtc(LocalDateTime.of(2026, 12, 6, 18, 0))).isEqualTo("2026-12-06T21:00:00Z");
    }

    @Test @DisplayName("3.7 Duration")
    void ex7() {
        Instant ini = Instant.parse("2026-12-06T10:00:00Z");
        assertThat(Ex03OptionalETime.duracaoLegivel(ini, ini.plusSeconds(135 * 60))).isEqualTo("2h 15min");
    }
}
