package com.estudo.java.java08;

import com.estudo.java.Pedido;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.*;
import java.util.stream.*;

/** Java 8 (LTS, 2014): a virada funcional. */
public final class Java8 {

    private Java8() {}

    // ---------- 1. Interfaces funcionais e lambdas ----------

    /** Qualquer interface com UM metodo abstrato aceita lambda. A anotacao so garante isso em compilacao. */
    @FunctionalInterface
    public interface Desconto {
        double aplicar(double valor);

        // default method: interfaces ganharam comportamento sem quebrar quem ja implementava
        default Desconto depois(Desconto outro) {
            return v -> outro.aplicar(aplicar(v));
        }

        // static method em interface: fabrica junto do tipo
        static Desconto percentual(double pct) {
            return v -> v * (1 - pct / 100);
        }
    }

    public static double precoFinal(double valor) {
        Desconto dezPorCento = Desconto.percentual(10);
        Desconto menosCinco = v -> v - 5;
        return dezPorCento.depois(menosCinco).aplicar(valor); // (100 * 0.9) - 5 = 85
    }

    /** As 4 do java.util.function que mais aparecem: Function, Predicate, Supplier, Consumer. */
    public static List<String> clientesVip(List<Pedido> pedidos) {
        Predicate<Pedido> caro = p -> p.valor() >= 500;
        Function<Pedido, String> cliente = Pedido::cliente;           // method reference
        Function<String, String> maiusculo = String::toUpperCase;      // metodo de instancia "de qualquer objeto"
        return pedidos.stream()
                .filter(caro)
                .map(cliente.andThen(maiusculo))
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ---------- 2. Streams ----------

    /** groupingBy + downstream collector: o "GROUP BY ... SUM" do Java. */
    public static Map<String, Double> totalPorCategoria(List<Pedido> pedidos) {
        return pedidos.stream()
                .collect(Collectors.groupingBy(Pedido::categoria, TreeMap::new,
                        Collectors.summingDouble(Pedido::valor)));
    }

    /** partitioningBy sempre devolve as chaves true e false. */
    public static Map<Boolean, Long> acimaDe(List<Pedido> pedidos, double limite) {
        return pedidos.stream()
                .collect(Collectors.partitioningBy(p -> p.valor() > limite, Collectors.counting()));
    }

    /** flatMap achata Stream<Stream<T>> em Stream<T>. */
    public static List<String> palavrasUnicas(List<String> frases) {
        return frases.stream()
                .flatMap(f -> Arrays.stream(f.toLowerCase().split("\\s+")))
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /** reduce: identidade + acumulador associativo. Para somar, prefira mapToDouble().sum(). */
    public static double total(List<Pedido> pedidos) {
        return pedidos.stream().map(Pedido::valor).reduce(0.0, Double::sum);
    }

    public static DoubleSummaryStatistics estatisticas(List<Pedido> pedidos) {
        return pedidos.stream().mapToDouble(Pedido::valor).summaryStatistics();
    }

    /** toMap com funcao de merge: sem ela, chave repetida lanca IllegalStateException. */
    public static Map<String, Double> maiorPedidoPorCliente(List<Pedido> pedidos) {
        return pedidos.stream()
                .collect(Collectors.toMap(Pedido::cliente, Pedido::valor, Math::max, TreeMap::new));
    }

    // ---------- 3. Optional ----------

    /** Optional e para RETORNO de metodo. Nao use como campo nem parametro. */
    public static Optional<Pedido> buscar(List<Pedido> pedidos, long id) {
        return pedidos.stream().filter(p -> p.id() == id).findFirst();
    }

    public static String categoriaDoPedido(List<Pedido> pedidos, long id) {
        return buscar(pedidos, id)
                .map(Pedido::categoria)
                .map(String::toUpperCase)
                .orElse("DESCONHECIDA"); // orElseGet(() -> ...) quando o padrao e caro de calcular
    }

    // ---------- 4. java.time ----------

    /** Imutavel e thread-safe, ao contrario de Date/Calendar. */
    public static Map<String, Object> datas() {
        LocalDate vencimento = LocalDate.of(2026, 1, 31).plusMonths(1);          // 2026-02-28 (ajusta o fim do mes)
        long dias = ChronoUnit.DAYS.between(LocalDate.of(2026, 1, 1), vencimento);
        Period periodo = Period.between(LocalDate.of(1990, 5, 20), LocalDate.of(2026, 12, 6));
        Duration duracao = Duration.ofMinutes(135);
        ZonedDateTime sp = LocalDateTime.of(2026, 12, 6, 18, 0).atZone(ZoneId.of("America/Sao_Paulo"));
        Instant instante = sp.toInstant();                                        // sempre UTC
        String formatado = sp.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("vencimento", vencimento);
        r.put("dias", dias);
        r.put("anos", periodo.getYears());
        r.put("duracao", duracao.toString());   // PT2H15M (ISO-8601)
        r.put("utc", instante.toString());
        r.put("formatado", formatado);
        return r;
    }

    // ---------- 5. CompletableFuture ----------

    /** Composicao assincrona: duas chamadas em paralelo, junta o resultado, trata erro. */
    public static CompletableFuture<String> resumoAssincrono(long clienteId) {
        CompletableFuture<String> nome = CompletableFuture.supplyAsync(() -> "cliente-" + clienteId);
        CompletableFuture<Double> saldo = CompletableFuture.supplyAsync(() -> {
            if (clienteId < 0) throw new IllegalArgumentException("id invalido");
            return clienteId * 10.0;
        });
        return nome.thenCombine(saldo, (n, s) -> n + " tem saldo " + s)
                .exceptionally(ex -> "erro: " + ex.getCause().getMessage());
    }

    public static void main(String[] args) {
        List<Pedido> pedidos = Pedido.amostra();
        System.out.println("precoFinal(100) = " + precoFinal(100));
        System.out.println("clientesVip = " + clientesVip(pedidos));
        System.out.println("totalPorCategoria = " + totalPorCategoria(pedidos));
        System.out.println("acimaDe(200) = " + acimaDe(pedidos, 200));
        System.out.println("maiorPedidoPorCliente = " + maiorPedidoPorCliente(pedidos));
        System.out.println("estatisticas = " + estatisticas(pedidos));
        System.out.println("categoriaDoPedido(99) = " + categoriaDoPedido(pedidos, 99));
        System.out.println("datas = " + datas());
        System.out.println("async = " + resumoAssincrono(7).join());
    }
}
