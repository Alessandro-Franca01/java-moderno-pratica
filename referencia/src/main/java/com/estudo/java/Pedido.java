package com.estudo.java;

import java.time.LocalDate;
import java.util.List;

/**
 * Modelo usado em todos os exemplos. (Record e do Java 16; aqui ele so evita
 * boilerplate para os exemplos das versoes anteriores.)
 */
public record Pedido(long id, String cliente, String categoria, double valor, LocalDate data) {

    public static List<Pedido> amostra() {
        return List.of(
                new Pedido(1, "ana", "livros", 120.0, LocalDate.of(2026, 1, 10)),
                new Pedido(2, "bruno", "eletronicos", 2500.0, LocalDate.of(2026, 1, 15)),
                new Pedido(3, "ana", "eletronicos", 800.0, LocalDate.of(2026, 2, 3)),
                new Pedido(4, "carla", "livros", 45.5, LocalDate.of(2026, 2, 20)),
                new Pedido(5, "bruno", "casa", 300.0, LocalDate.of(2026, 3, 1)),
                new Pedido(6, "ana", "casa", 150.0, LocalDate.of(2026, 3, 8)));
    }
}
