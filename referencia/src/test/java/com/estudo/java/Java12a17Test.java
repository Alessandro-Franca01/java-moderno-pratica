package com.estudo.java;

import com.estudo.java.java17.Java12a17;
import com.estudo.java.java17.Java12a17.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class Java12a17Test {

    @Test
    void switchExpression() {
        assertThat(Java12a17.tipoDeDia(Dia.DOM)).isEqualTo("fim de semana");
        assertThat(Java12a17.tipoDeDia(Dia.SEX)).isEqualTo("quase fim de semana");
        assertThat(Java12a17.tipoDeDia(Dia.TER)).isEqualTo("util");
    }

    @Test
    void textBlocks() {
        assertThat(Java12a17.jsonDoPedido(1, "ana")).isEqualTo("{\n  \"id\": 1,\n  \"cliente\": \"ana\"\n}");
        assertThat(Java12a17.sql()).isEqualTo("SELECT id, cliente FROM pedidos WHERE valor > ?");
    }

    @Test
    void recordsValidamNormalizamEComparamPorValor() {
        assertThat(Dinheiro.reais(10.5).mais(Dinheiro.reais(0.25))).isEqualTo(new Dinheiro(1075, "BRL"));
        assertThat(new Dinheiro(1, "usd").moeda()).isEqualTo("USD");
        assertThatThrownBy(() -> new Dinheiro(-1, "BRL")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void patternMatchingInstanceof() {
        assertThat(Java12a17.descrever("java")).isEqualTo("texto com 4 letras");
        assertThat(Java12a17.descrever(" ")).isEqualTo("outro");
        assertThat(Java12a17.descrever(41)).isEqualTo("inteiro 42");
    }

    @Test
    void sealed() {
        assertThat(Java12a17.taxa17(new Cartao("4111", 3))).isEqualTo("4%");
        assertThat(Java12a17.taxa17(new Boleto())).isEqualTo("R$ 3,50");
        assertThat(Pagamento.class.isSealed()).isTrue();
        assertThat(Pagamento.class.getPermittedSubclasses()).hasSize(3);
    }

    @Test
    void teeingToListECompacto() {
        assertThat(Java12a17.ticketMedio(Pedido.amostra())).isCloseTo(652.58, within(0.01));
        assertThat(Java12a17.clientes(Pedido.amostra())).containsExactly("ana", "bruno", "carla");
        assertThat(Java12a17.compacto(1_250_000)).contains("mi");
    }
}
