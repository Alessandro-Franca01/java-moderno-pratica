package com.estudo.pratica;

import com.estudo.pratica.Ex05Records.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class Ex05RecordsTest {

    @Test @DisplayName("exemplo: validacao e wither")
    void exemplo() {
        var p = new Produto("livro", 50);
        assertThat(p.comPreco(40)).isEqualTo(new Produto("livro", 40));
        assertThat(p).isEqualTo(new Produto("livro", 50)); // equals por valor
        assertThatThrownBy(() -> new Produto("x", -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test @DisplayName("5.1 construtor compacto valida e normaliza")
    void ex1() {
        var e = new Email("  Ana@Exemplo.COM ");
        assertThat(e.valor()).isEqualTo("ana@exemplo.com");
        assertThat(e.dominio()).isEqualTo("exemplo.com");
        assertThatThrownBy(() -> new Email("sem-arroba")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Email(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test @DisplayName("5.2 Intervalo")
    void ex2() {
        var i = new Intervalo(5, 10);
        assertThat(i.contem(5)).isTrue();
        assertThat(i.contem(11)).isFalse();
        assertThat(i.sobrepoe(new Intervalo(10, 12))).isTrue();
        assertThat(i.sobrepoe(new Intervalo(11, 12))).isFalse();
        assertThatThrownBy(() -> new Intervalo(3, 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test @DisplayName("5.3 imutabilidade rasa")
    void ex3() {
        var lista = new ArrayList<>(List.of(new Produto("a", 10), new Produto("b", 5)));
        var c = new Carrinho(lista);
        lista.add(new Produto("c", 100));
        assertThat(c.itens()).hasSize(2);
        assertThat(c.total()).isEqualTo(15.0);
        assertThatThrownBy(() -> c.itens().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test @DisplayName("5.4 record generico")
    void ex4() {
        assertThat(new Par<>("a", 1).invertido()).isEqualTo(new Par<>(1, "a"));
    }

    @Test @DisplayName("5.5 record local")
    void ex5() {
        assertThat(Ex05Records.nomesPorPrecoComDesconto(List.of(new Produto("caro", 90), new Produto("barato", 10), new Produto("medio", 50))))
                .containsExactly("barato", "medio", "caro");
    }
}
