package com.estudo.pratica;

import java.util.*;
import java.util.stream.*;

/**
 * EXERCICIO 02 - Streams (Java 8, com extras do 9 e 16)
 *
 * Um stream e um pipeline: fonte -> operacoes intermediarias (lazy) -> operacao terminal.
 * Nada roda ate a terminal (collect, toList, count, sum, findFirst...).
 *
 * Collectors mais usados:
 *   groupingBy(chave)                     Map<K, List<T>>
 *   groupingBy(chave, downstream)         Map<K, X>  (counting, summingDouble, mapping, toSet...)
 *   partitioningBy(predicado)             Map<Boolean, List<T>>  (sempre com true e false)
 *   toMap(chave, valor, merge)            sem merge, chave repetida lanca IllegalStateException
 *   joining(", ")                         junta strings
 *
 * Cuidados: stream nao e reutilizavel; evite efeito colateral dentro de map/filter;
 * parallelStream raramente compensa em codigo de servidor.
 */
public final class Ex02Streams {

    private Ex02Streams() {}

    // EXEMPLO RESOLVIDO ------------------------------------------------

    /** Total por cliente, ordenado pelo nome (TreeMap). */
    public static Map<String, Double> totalPorCliente(List<Pedido> pedidos) {
        return pedidos.stream()
                .collect(Collectors.groupingBy(
                        Pedido::cliente,                          // chave
                        TreeMap::new,                             // tipo do mapa
                        Collectors.summingDouble(Pedido::valor)));// o que fazer com cada grupo
    }

    // EXERCICIOS -------------------------------------------------------

    /**
     * 2.1 Nomes dos clientes (sem repetir, em ordem alfabetica) que fizeram pedido acima de `minimo`.
     * Use filter, map, distinct, sorted e toList().
     */
    public static List<String> clientesComPedidoAcimaDe(List<Pedido> pedidos, double minimo) {
        return pedidos.stream()
                .filter(p -> p.valor() > minimo)
                .map(Pedido::cliente)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * 2.2 Quantidade de pedidos por categoria. Ex.: {casa=2, eletronicos=2, livros=2}
     * Dica: groupingBy + Collectors.counting(). Devolva um TreeMap para a ordem ser previsivel.
     */
    public static Map<String, Long> quantidadePorCategoria(List<Pedido> pedidos) {
        return pedidos.stream()
                .collect(Collectors.groupingBy(Pedido::categoria, TreeMap::new, Collectors.counting()));
    }

    /**
     * 2.3 Para cada cliente, o conjunto de categorias que ele comprou.
     * Ex.: ana -> [casa, eletronicos, livros]
     * Dica: groupingBy(cliente, TreeMap::new, mapping(categoria, toCollection(TreeSet::new)))
     */
    public static Map<String, Set<String>> categoriasPorCliente(List<Pedido> pedidos) {
        return pedidos.stream()
                .collect(Collectors.groupingBy(Pedido::cliente, TreeMap::new,
                        Collectors.mapping(Pedido::categoria, Collectors.toCollection(TreeSet::new))));
    }

    /**
     * 2.4 O cliente que mais gastou no total, se houver pedidos.
     * Dica: reaproveite totalPorCliente, depois entrySet().stream().max(Map.Entry.comparingByValue()).
     */
    public static Optional<String> melhorCliente(List<Pedido> pedidos) {
        return totalPorCliente(pedidos).entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    /**
     * 2.5 Os `n` pedidos mais caros, do maior para o menor, como "id:valor".
     * Ex.: n=2 -> ["2:2500.0", "3:800.0"]
     * Dica: sorted(Comparator.comparingDouble(Pedido::valor).reversed()) e limit(n).
     */
    public static List<String> topN(List<Pedido> pedidos, int n) {
        return pedidos.stream()
                .sorted(Comparator.comparingDouble(Pedido::valor).reversed())
                .limit(n)
                .map(p -> p.id() + ":" + p.valor())
                .toList();
    }

    /**
     * 2.6 Todas as palavras distintas (minusculas, ordenadas) de varias frases.
     * Dica: flatMap transforma cada frase num Stream de palavras. Arrays.stream(frase.split("\\s+"))
     */
    public static List<String> palavras(List<String> frases) {
        return frases.stream()
                .flatMap(f -> Arrays.stream(f.toLowerCase().split("\\s+")))
                .filter(s -> !s.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * 2.7 Separe valores em "baratos" (<= 200) e "caros" e devolva a SOMA de cada grupo.
     * Ex.: {false=3600.0, true=315.5}  (true = barato)
     * Dica: partitioningBy(predicado, summingDouble(...))
     */
    public static Map<Boolean, Double> somaBaratosECaros(List<Pedido> pedidos) {
        return pedidos.stream()
                .collect(Collectors.partitioningBy(p -> p.valor() <= 200,
                        Collectors.summingDouble(Pedido::valor)));
    }

    /**
     * 2.8 Gere os primeiros numeros da sequencia de Fibonacci menores que `limite`.
     * Ex.: limite 20 -> [0, 1, 1, 2, 3, 5, 8, 13]
     * Dica: Stream.iterate(new long[]{0, 1}, f -> new long[]{f[1], f[0] + f[1]}) + takeWhile (Java 9).
     */
    public static List<Long> fibonacciAte(long limite) {
        return Stream.iterate(new long[]{0, 1}, f -> new long[]{f[1], f[0] + f[1]})
                .map(f -> f[0])
                .takeWhile(n -> n < limite)
                .toList();
    }
}
