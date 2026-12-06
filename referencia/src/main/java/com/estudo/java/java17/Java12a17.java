package com.estudo.java.java17;

import com.estudo.java.Pedido;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/** Java 12 a 17 (LTS, 2021): a linguagem fica mais expressiva. */
public final class Java12a17 {

    private Java12a17() {}

    // ---------- Switch expressions (14) ----------

    public enum Dia { SEG, TER, QUA, QUI, SEX, SAB, DOM }

    /** Switch como EXPRESSAO: devolve valor, sem fall-through, e com enum o compilador exige todos os casos. */
    public static String tipoDeDia(Dia dia) {
        return switch (dia) {
            case SAB, DOM -> "fim de semana";
            case SEX -> {
                String s = "quase";
                yield s + " fim de semana";   // yield devolve valor de um bloco
            }
            default -> "util";
        };
    }

    // ---------- Text blocks (15) ----------

    /** Indentacao comum e removida; \ no fim junta linhas; formatted() (15) substitui String.format. */
    public static String jsonDoPedido(long id, String cliente) {
        return """
                {
                  "id": %d,
                  "cliente": "%s"
                }""".formatted(id, cliente);
    }

    public static String sql() {
        return """
                SELECT id, cliente \
                FROM pedidos \
                WHERE valor > ?""";
    }

    // ---------- Records (16) ----------

    /**
     * Record = classe de dados imutavel: construtor, getters, equals/hashCode/toString.
     * Construtor compacto valida e normaliza. Campos sao final (imutabilidade rasa!).
     */
    public record Dinheiro(long centavos, String moeda) {
        public Dinheiro {
            if (centavos < 0) throw new IllegalArgumentException("negativo");
            moeda = Objects.requireNonNull(moeda).toUpperCase();
        }

        public static Dinheiro reais(double valor) {
            return new Dinheiro(Math.round(valor * 100), "brl");
        }

        /** "Wither": record nao tem setter, entao cria uma copia. */
        public Dinheiro mais(Dinheiro outro) {
            if (!moeda.equals(outro.moeda)) throw new IllegalArgumentException("moedas diferentes");
            return new Dinheiro(centavos + outro.centavos, moeda);
        }
    }

    // ---------- Pattern matching para instanceof (16) ----------

    public static String descrever(Object o) {
        if (o instanceof String s && !s.isBlank()) return "texto com " + s.length() + " letras";
        if (o instanceof Integer i) return "inteiro " + (i + 1);
        return "outro";
    }

    // ---------- Sealed classes (17) ----------

    /** sealed: so os tipos listados em permits podem implementar. Hierarquia fechada e conhecida. */
    public sealed interface Pagamento permits Pix, Cartao, Boleto {}
    public record Pix(String chave) implements Pagamento {}
    public record Cartao(String numero, int parcelas) implements Pagamento {}
    public non-sealed static class Boleto implements Pagamento {} // non-sealed reabre a hierarquia daqui pra baixo

    /** No 17 ainda e if/instanceof. No 21 vira switch exaustivo (ver Java18a21). */
    public static String taxa17(Pagamento p) {
        if (p instanceof Pix) return "0%";
        if (p instanceof Cartao c) return c.parcelas() > 1 ? "4%" : "2%";
        return "R$ 3,50";
    }

    // ---------- APIs menores ----------

    /** Collectors.teeing (12): dois coletores numa passada so, depois combina. */
    public static double ticketMedio(List<Pedido> pedidos) {
        return pedidos.stream().collect(Collectors.teeing(
                Collectors.summingDouble(Pedido::valor),
                Collectors.counting(),
                (soma, qtd) -> qtd == 0 ? 0 : soma / qtd));
    }

    /** Stream.toList() (16): mais curto e ja imutavel. */
    public static List<String> clientes(List<Pedido> pedidos) {
        return pedidos.stream().map(Pedido::cliente).distinct().toList();
    }

    /** Formato compacto de numero (12): 1,2 mil / 3 mi. */
    public static String compacto(long n) {
        return NumberFormat.getCompactNumberInstance(Locale.forLanguageTag("pt-BR"), NumberFormat.Style.SHORT).format(n);
    }

    public static void main(String[] args) {
        System.out.println(tipoDeDia(Dia.SEX));
        System.out.println(jsonDoPedido(1, "ana"));
        System.out.println(sql());
        System.out.println(Dinheiro.reais(10.5).mais(Dinheiro.reais(0.25)));
        System.out.println(descrever("java"));
        System.out.println(taxa17(new Cartao("4111", 3)));
        System.out.println("ticketMedio = " + ticketMedio(Pedido.amostra()));
        System.out.println("compacto = " + compacto(1_250_000));
    }
}
