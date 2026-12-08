package com.estudo.kotlin.coroutines;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * O MESMO painel do B01, escrito em Java de três jeitos, para comparar com painelParalelo().
 * Sim: Java e Kotlin convivem no mesmo módulo; o Gradle compila os dois (veja o módulo 03).
 */
public class ComparacaoJava {

    record PerfilJ(long id, String nome) {}
    record PainelJ(PerfilJ perfil, List<String> pedidos, List<String> recomendacoes) {}

    static PerfilJ perfil(long id) { dormir(100); return new PerfilJ(id, "Cliente " + id); }
    static List<String> pedidos(long id) { dormir(150); return List.of("pedido 1", "pedido 2"); }
    static List<String> recomendacoes(long id) { dormir(200); return List.of("Livro de Kotlin"); }

    /** 1) CompletableFuture: funciona, mas cancelamento e erros espalham callbacks. */
    static PainelJ comCompletableFuture(long id) {
        var p = CompletableFuture.supplyAsync(() -> perfil(id));
        var ped = CompletableFuture.supplyAsync(() -> pedidos(id));
        var rec = CompletableFuture.supplyAsync(() -> recomendacoes(id))
                .completeOnTimeout(List.of("mais vendidos"), 1, TimeUnit.SECONDS);
        return CompletableFuture.allOf(p, ped, rec)
                .thenApply(v -> new PainelJ(p.join(), ped.join(), rec.join()))
                .join();
        // Se "pedidos" falhar, "perfil" e "recomendacoes" continuam rodando (sem cancelamento automático).
    }

    /** 2) Virtual threads (Java 21+): código bloqueante simples, threads baratas. */
    static PainelJ comVirtualThreads(long id) throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var p = executor.submit(() -> perfil(id));
            var ped = executor.submit(() -> pedidos(id));
            var rec = executor.submit(() -> recomendacoes(id));
            return new PainelJ(p.get(), ped.get(), rec.get());
        }
        // Mais legível, mas a "estrutura" (cancelar irmãs na falha) ainda é manual.
        // O StructuredTaskScope (preview no Java 25) traz o que o coroutineScope do Kotlin já faz.
    }

    private static void dormir(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new RuntimeException(e); }
    }

    public static void main(String[] args) throws Exception {
        long t = System.currentTimeMillis();
        System.out.println(comCompletableFuture(1) + " em " + (System.currentTimeMillis() - t) + "ms");
        t = System.currentTimeMillis();
        System.out.println(comVirtualThreads(1) + " em " + (System.currentTimeMillis() - t) + "ms");
    }
}
