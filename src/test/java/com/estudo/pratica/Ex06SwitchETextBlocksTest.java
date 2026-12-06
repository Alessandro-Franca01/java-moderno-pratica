package com.estudo.pratica;

import com.estudo.pratica.Ex06SwitchETextBlocks.Status;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class Ex06SwitchETextBlocksTest {

    @Test @DisplayName("exemplo: switch exaustivo sobre enum")
    void exemplo() {
        assertThat(Ex06SwitchETextBlocks.podeCancelar(Status.PAGO)).isTrue();
        assertThat(Ex06SwitchETextBlocks.podeCancelar(Status.ENVIADO)).isFalse();
    }

    @Test @DisplayName("6.1 switch expression com throw")
    void ex1() {
        assertThat(Ex06SwitchETextBlocks.proximo(Status.NOVO)).isEqualTo(Status.PAGO);
        assertThat(Ex06SwitchETextBlocks.proximo(Status.ENVIADO)).isEqualTo(Status.ENTREGUE);
        assertThatThrownBy(() -> Ex06SwitchETextBlocks.proximo(Status.CANCELADO))
                .isInstanceOf(IllegalStateException.class).hasMessage("status final: CANCELADO");
    }

    @Test @DisplayName("6.2 varios rotulos e yield")
    void ex2() {
        assertThat(Ex06SwitchETextBlocks.frete("SP", 50)).isEqualTo(10.0);
        assertThat(Ex06SwitchETextBlocks.frete("SC", 1)).isEqualTo(15.0);
        assertThat(Ex06SwitchETextBlocks.frete("BA", 8)).isEqualTo(25.0);
        assertThat(Ex06SwitchETextBlocks.frete("BA", 11.2)).isEqualTo(35.0);
    }

    @Test @DisplayName("6.3 text block + formatted")
    void ex3() {
        assertThat(Ex06SwitchETextBlocks.json(7, Status.PAGO)).isEqualTo("{\n  \"id\": 7,\n  \"status\": \"PAGO\"\n}");
    }

    @Test @DisplayName("6.4 text block numa linha so")
    void ex4() {
        assertThat(Ex06SwitchETextBlocks.sql()).isEqualTo("SELECT * FROM pedidos WHERE status = ? ORDER BY id");
    }
}
