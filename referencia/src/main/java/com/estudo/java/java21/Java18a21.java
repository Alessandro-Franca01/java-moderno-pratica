package com.estudo.java.java21;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/** Java 18 a 21 (LTS, 2023): pattern matching completo e virtual threads. */
public final class Java18a21 {

    private Java18a21() {}

    // ---------- Pattern matching para switch + record patterns (21) ----------

    public sealed interface Pagamento permits Pix, Cartao, Boleto {}
    public record Pix(String chave) implements Pagamento {}
    public record Cartao(String bandeira, int parcelas) implements Pagamento {}
    public record Boleto(Endereco cobranca) implements Pagamento {}
    public record Endereco(String cidade, String uf) {}

    /**
     * Switch sobre tipo selado: SEM default. Se surgir um novo Pagamento, isto para de compilar,
     * e esse e o ganho. "when" e a guarda; o record pattern desmonta o objeto direto no case.
     */
    public static String taxa(Pagamento p) {
        return switch (p) {
            case Pix _ -> "0%";                                            // _ (Java 22), ver Java22
            case Cartao(var bandeira, int n) when n > 1 -> "4% (" + bandeira + " em " + n + "x)";
            case Cartao c -> "2% (" + c.bandeira() + ")";
            case Boleto(Endereco(var cidade, var uf)) when uf.equals("SP") -> "R$ 2,50 (" + cidade + ")";
            case Boleto b -> "R$ 3,50";
        };
    }

    /** Switch de tipo sobre Object: precisa de default; case null agora e permitido. */
    public static String formatar(Object o) {
        return switch (o) {
            case null -> "nulo";
            case Integer i when i > 1000 -> "inteiro grande";
            case Integer i -> "inteiro " + i;
            case String s -> "texto '" + s + "'";
            case int[] arr -> "array de " + arr.length;
            default -> o.getClass().getSimpleName();
        };
    }

    // ---------- Sequenced collections (21) ----------

    /** List, Deque, LinkedHashSet, LinkedHashMap, TreeSet... ganharam getFirst/getLast/reversed. */
    public static Map<String, Object> sequenciadas() {
        List<String> fila = new ArrayList<>(List.of("b", "c"));
        fila.addFirst("a");                                     // antes: fila.add(0, "a")
        LinkedHashSet<Integer> set = new LinkedHashSet<>(List.of(3, 1, 2));
        SequencedMap<String, Integer> mapa = new LinkedHashMap<>();
        mapa.put("x", 1);
        mapa.put("y", 2);
        mapa.putFirst("w", 0);

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("primeiro", fila.getFirst());                     // antes: fila.get(0)
        r.put("ultimo", fila.getLast());                        // antes: fila.get(fila.size() - 1)
        r.put("invertida", fila.reversed());                    // VIEW, nao copia
        r.put("setUltimo", set.getLast());
        r.put("mapaPrimeira", mapa.firstEntry().getKey());
        r.put("mapaInvertido", mapa.reversed().keySet());
        return r;
    }

    // ---------- Virtual threads (21) ----------

    /**
     * Uma virtual thread por tarefa. 10 mil tarefas que "esperam I/O" (sleep) terminam em ~1s,
     * porque a thread virtual libera a thread do SO enquanto bloqueia. Para trabalho de CPU nao ajuda.
     */
    public static int milharesDeTarefas(int quantidade, Duration espera) {
        AtomicInteger concluidas = new AtomicInteger();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {  // ExecutorService e AutoCloseable (19)
            IntStream.range(0, quantidade).forEach(i -> executor.submit(() -> {
                Thread.sleep(espera);
                concluidas.incrementAndGet();
                return i;
            }));
        } // close() espera todas
        return concluidas.get();
    }

    public static boolean ehVirtual() throws InterruptedException {
        var resultado = new boolean[1];
        Thread t = Thread.ofVirtual().name("minha-virtual").start(() -> resultado[0] = Thread.currentThread().isVirtual());
        t.join();
        return resultado[0];
    }

    // ---------- APIs menores ----------

    public static List<Object> miudezas() {
        return List.of(
                Math.clamp(150, 0, 100),                                   // 21
                new StringBuilder().repeat("ab", 3).toString(),             // 21
                List.of("a,b;c".splitWithDelimiters("[,;]", 0)),           // 21
                "Java".indexOf('a', 2, 4));                                 // 21: indexOf com fim
    }

    public static void main(String[] args) throws Exception {
        System.out.println(taxa(new Cartao("visa", 3)));
        System.out.println(taxa(new Boleto(new Endereco("Campinas", "SP"))));
        System.out.println(formatar(null) + " / " + formatar(5000) + " / " + formatar(new int[3]));
        System.out.println(sequenciadas());
        long ini = System.nanoTime();
        int n = milharesDeTarefas(10_000, Duration.ofMillis(200));
        System.out.printf("%d tarefas virtuais em %d ms%n", n, (System.nanoTime() - ini) / 1_000_000);
        System.out.println("virtual? " + ehVirtual());
        System.out.println(miudezas());
    }
}
