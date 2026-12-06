package com.estudo.pratica;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Function;

/**
 * EXERCICIO 08 - CompletableFuture (8/9) e virtual threads (21)
 *
 * CompletableFuture:
 *   supplyAsync(() -> x)          roda em outra thread (ForkJoinPool comum, ou o executor passado)
 *   thenApply(f)                  map
 *   thenCompose(f)                flatMap (f devolve outro CompletableFuture)
 *   thenCombine(outro, (a, b))    junta dois que rodam em paralelo
 *   exceptionally / handle        trata erro
 *   orTimeout / completeOnTimeout (Java 9)
 *   allOf(...).join()             espera todos
 *
 * Virtual threads (21): threads baratas da JVM. Ao bloquear em I/O liberam a thread do SO.
 *   try (var ex = Executors.newVirtualThreadPerTaskExecutor()) { ex.submit(...); }  // close espera
 *   Regras: uma por tarefa (nao faca pool); limite o RECURSO com Semaphore; nao ajudam em CPU.
 */
public final class Ex08Concorrencia {

    private Ex08Concorrencia() {}

    // EXEMPLO RESOLVIDO ------------------------------------------------

    /** Busca preco e estoque em paralelo e junta. Se der erro, devolve "indisponivel". */
    public static String resumo(Function<String, Double> preco, Function<String, Integer> estoque, String sku) {
        CompletableFuture<Double> p = CompletableFuture.supplyAsync(() -> preco.apply(sku));
        CompletableFuture<Integer> e = CompletableFuture.supplyAsync(() -> estoque.apply(sku));
        return p.thenCombine(e, (vp, ve) -> sku + ": R$ " + vp + " (" + ve + " un)")
                .exceptionally(ex -> sku + ": indisponivel")
                .join();
    }

    // EXERCICIOS -------------------------------------------------------

    /**
     * 8.1 Chame `servico` para cada id EM PARALELO e devolva os resultados na mesma ordem dos ids.
     * Dica: map para CompletableFuture, allOf(...).join(), depois map(CompletableFuture::join).
     */
    public static List<String> buscarTodos(List<Integer> ids, Function<Integer, String> servico) {
        List<CompletableFuture<String>> fs = ids.stream()
                .map(id -> CompletableFuture.supplyAsync(() -> servico.apply(id)))
                .toList();
        CompletableFuture.allOf(fs.toArray(CompletableFuture[]::new)).join();
        return fs.stream().map(CompletableFuture::join).toList();
    }

    /**
     * 8.2 Rode a chamada lenta; se passar de `limite`, devolva "fallback".
     * Dica: completeOnTimeout(valor, tempo, unidade) (Java 9).
     */
    public static String comFallback(Callable<String> chamada, Duration limite) {
        return CompletableFuture.supplyAsync(() -> {
                    try {
                        return chamada.call();
                    } catch (Exception e) {
                        throw new CompletionException(e);
                    }
                })
                .completeOnTimeout("fallback", limite.toMillis(), TimeUnit.MILLISECONDS)
                .join();
    }

    /**
     * 8.3 Execute `quantidade` tarefas, uma virtual thread para cada. Cada tarefa dorme `espera`
     * (simula I/O) e incrementa um contador. Devolva quantas terminaram.
     * O teste roda 10.000 tarefas de 100 ms e espera terminar em poucos segundos.
     */
    public static int executarVirtuais(int quantidade, Duration espera) {
        LongAdder feitas = new LongAdder();
        try (var ex = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < quantidade; i++) {
                ex.submit(() -> {
                    Thread.sleep(espera);
                    feitas.increment();
                    return null;
                });
            }
        }
        return feitas.intValue();
    }

    /**
     * 8.4 Mesmo que 8.3, mas no maximo `limite` tarefas podem estar "dentro do recurso" ao mesmo tempo
     * (pense num pool de 10 conexoes de banco). Devolva o PICO de tarefas simultaneas observado.
     * Dica: Semaphore(limite); acquire antes, release no finally; AtomicInteger para ativas e pico
     * (pico.accumulateAndGet(ativas.incrementAndGet(), Math::max)).
     */
    public static int picoComSemaforo(int quantidade, int limite) {
        Semaphore sem = new Semaphore(limite);
        AtomicInteger ativas = new AtomicInteger(), pico = new AtomicInteger();
        try (var ex = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < quantidade; i++) {
                ex.submit(() -> {
                    sem.acquire();
                    try {
                        pico.accumulateAndGet(ativas.incrementAndGet(), Math::max);
                        Thread.sleep(5);
                        ativas.decrementAndGet();
                    } finally {
                        sem.release();
                    }
                    return null;
                });
            }
        }
        return pico.get();
    }

    /**
     * 8.5 Conte palavras em paralelo SEM perder contagem.
     * Dica: ConcurrentHashMap.merge e atomico por chave (get + put nao e!).
     */
    public static Map<String, Integer> contarEmParalelo(List<String> palavras) {
        ConcurrentHashMap<String, Integer> mapa = new ConcurrentHashMap<>();
        palavras.parallelStream().forEach(p -> mapa.merge(p, 1, Integer::sum));
        return mapa;
    }
}
