package com.estudo.java.java22;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Java 22 (2024, nao LTS): variaveis sem nome e a FFM API final. */
public final class Java22 {

    private Java22() {}

    // ---------- Unnamed variables & patterns: _ (JEP 456) ----------

    public record Ponto(int x, int y) {}

    /** _ diz "existe, mas nao vou usar": em catch, lambda, for, try-with-resources e patterns. */
    public static int contarValidos(List<String> numeros) {
        int validos = 0;
        for (String s : numeros) {
            try {
                Integer.parseInt(s);
                validos++;
            } catch (NumberFormatException _) {   // nao precisa nomear "e" que nunca e lida
                // ignora
            }
        }
        return validos;
    }

    public static Map<String, Integer> tamanhoPorChave(List<String> palavras) {
        return palavras.stream().collect(Collectors.toMap(p -> p, String::length, (a, _) -> a));
    }

    /** No pattern, _ ignora o componente: so interessa o x. */
    public static boolean noEixoY(Object o) {
        return o instanceof Ponto(int x, _) && x == 0;
    }

    // ---------- Foreign Function & Memory API (JEP 454) ----------

    /**
     * Substituto moderno do JNI: chama uma funcao C (strlen da libc) sem escrever C.
     * Arena controla o tempo de vida da memoria fora do heap (liberada no fim do try).
     */
    public static long strlenNativo(String texto) throws Throwable {
        Linker linker = Linker.nativeLinker();
        MethodHandle strlen = linker.downcallHandle(
                linker.defaultLookup().find("strlen").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS));
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment cString = arena.allocateFrom(texto);   // copia para memoria nativa com \0
            return (long) strlen.invokeExact(cString);
        }
    }

    /** Memoria fora do heap, sem GC e sem Unsafe: soma de um array nativo de ints. */
    public static long somaForaDoHeap(int n) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment seg = arena.allocate(ValueLayout.JAVA_INT, n);
            for (int i = 0; i < n; i++) seg.setAtIndex(ValueLayout.JAVA_INT, i, i + 1);
            long soma = 0;
            for (int i = 0; i < n; i++) soma += seg.getAtIndex(ValueLayout.JAVA_INT, i);
            return soma;
        }
    }

    public static void main(String[] args) throws Throwable {
        System.out.println("validos = " + contarValidos(List.of("1", "x", "3")));
        System.out.println("noEixoY = " + noEixoY(new Ponto(0, 9)));
        System.out.println("strlen nativo = " + strlenNativo("Java 22"));
        System.out.println("soma fora do heap = " + somaForaDoHeap(100));
    }
}
