package com.estudo.java.avancado;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.ReentrantLock;

/** Concorrencia no Java moderno: o que usar no lugar de synchronized/new Thread. */
public final class Concorrencia {

    private Concorrencia() {}

    /**
     * Contador com muitas threads escrevendo: LongAdder espalha a contencao em celulas
     * e e mais rapido que AtomicLong quando ha muita escrita e pouca leitura.
     */
    public static long contarEmParalelo(int threads, int incrementosPorThread) {
        LongAdder contador = new LongAdder();
        try (var exec = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int t = 0; t < threads; t++) {
                exec.submit(() -> {
                    for (int i = 0; i < incrementosPorThread; i++) contador.increment();
                });
            }
        }
        return contador.sum();
    }

    /** ConcurrentHashMap.merge e atomico por chave: nada de get + put com corrida. */
    public static Map<String, Integer> contarPalavras(List<String> palavras) {
        ConcurrentHashMap<String, Integer> mapa = new ConcurrentHashMap<>();
        palavras.parallelStream().forEach(p -> mapa.merge(p, 1, Integer::sum));
        return mapa;
    }

    /**
     * Virtual threads + Semaphore: milhares de tarefas, mas no maximo N ao mesmo tempo
     * batendo no recurso (ex.: pool de conexoes). Nao faca pool de virtual threads; limite o recurso.
     */
    public static int maximoSimultaneo(int tarefas, int limite) throws InterruptedException {
        Semaphore semaforo = new Semaphore(limite);
        var ativas = new java.util.concurrent.atomic.AtomicInteger();
        var pico = new java.util.concurrent.atomic.AtomicInteger();
        try (var exec = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < tarefas; i++) {
                exec.submit(() -> {
                    semaforo.acquire();
                    try {
                        pico.accumulateAndGet(ativas.incrementAndGet(), Math::max);
                        Thread.sleep(Duration.ofMillis(5));
                        ativas.decrementAndGet();
                    } finally {
                        semaforo.release();
                    }
                    return null;
                });
            }
        }
        return pico.get();
    }

    /**
     * ReentrantLock no lugar de synchronized em codigo com virtual threads:
     * ate o Java 23, bloquear dentro de synchronized "prende" (pin) a thread do SO.
     * (Corrigido no JDK 24, JEP 491.)
     */
    public static final class Conta {
        private final ReentrantLock lock = new ReentrantLock();
        private long saldo;

        public void depositar(long valor) {
            lock.lock();
            try {
                saldo += valor;
            } finally {
                lock.unlock();
            }
        }

        public long saldo() {
            return saldo;
        }
    }

    /** CompletableFuture com timeout (9) e fallback: a chamada lenta nao derruba a resposta. */
    public static String comTimeout(Duration demora, Duration limite) {
        return CompletableFuture.supplyAsync(() -> {
                    try {
                        Thread.sleep(demora);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return "resposta";
                })
                .completeOnTimeout("fallback", limite.toMillis(), TimeUnit.MILLISECONDS)
                .join();
    }

    /** allOf: dispara N chamadas em paralelo e junta tudo. */
    public static List<Integer> todas(List<Integer> ids) {
        List<CompletableFuture<Integer>> fs = ids.stream()
                .map(id -> CompletableFuture.supplyAsync(() -> id * id))
                .toList();
        CompletableFuture.allOf(fs.toArray(CompletableFuture[]::new)).join();
        return fs.stream().map(CompletableFuture::join).toList();
    }
}
