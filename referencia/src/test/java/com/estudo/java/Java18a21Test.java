package com.estudo.java;

import com.estudo.java.java21.Java18a21;
import com.estudo.java.java21.Java18a21.*;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class Java18a21Test {

    @Test
    void switchComRecordPatternsEGuardas() {
        assertThat(Java18a21.taxa(new Pix("x"))).isEqualTo("0%");
        assertThat(Java18a21.taxa(new Cartao("visa", 3))).isEqualTo("4% (visa em 3x)");
        assertThat(Java18a21.taxa(new Cartao("visa", 1))).isEqualTo("2% (visa)");
        assertThat(Java18a21.taxa(new Boleto(new Endereco("Campinas", "SP")))).isEqualTo("R$ 2,50 (Campinas)");
        assertThat(Java18a21.taxa(new Boleto(new Endereco("Recife", "PE")))).isEqualTo("R$ 3,50");
    }

    @Test
    void switchDeTipoComNull() {
        assertThat(Java18a21.formatar(null)).isEqualTo("nulo");
        assertThat(Java18a21.formatar(5)).isEqualTo("inteiro 5");
        assertThat(Java18a21.formatar(5000)).isEqualTo("inteiro grande");
        assertThat(Java18a21.formatar(2.5)).isEqualTo("Double");
    }

    @Test
    void sequencedCollections() {
        var r = Java18a21.sequenciadas();
        assertThat(r.get("primeiro")).isEqualTo("a");
        assertThat(r.get("ultimo")).isEqualTo("c");
        assertThat(r.get("invertida")).isEqualTo(List.of("c", "b", "a"));
        assertThat(r.get("mapaPrimeira")).isEqualTo("w");
    }

    @Test
    void dezMilVirtualThreadsBloqueandoTerminamRapido() {
        long ini = System.nanoTime();
        assertThat(Java18a21.milharesDeTarefas(10_000, Duration.ofMillis(200))).isEqualTo(10_000);
        // com 10 mil threads de plataforma isto custaria muito mais memoria; sequencial seriam 2000 s
        assertThat(Duration.ofNanos(System.nanoTime() - ini)).isLessThan(Duration.ofSeconds(10));
    }

    @Test
    void threadVirtual() throws Exception {
        assertThat(Java18a21.ehVirtual()).isTrue();
    }

    @Test
    void miudezas() {
        assertThat(Java18a21.miudezas()).containsExactly(100, "ababab", List.of("a", ",", "b", ";", "c"), 3);
    }
}
