package com.estudo.pratica;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * EXERCICIO 10 - Java 22: variaveis sem nome (_) e Foreign Function & Memory API
 *
 * _ (JEP 456) marca algo que existe mas nao sera usado:
 *   catch (NumberFormatException _) { ... }
 *   (chave, _) -> chave
 *   case Ponto(int x, _) -> ...
 *   for (var _ : lista) contador++;
 *
 * FFM (JEP 454) substitui JNI:
 *   Linker.nativeLinker()              ponte para funcoes C
 *   linker.defaultLookup().find("x")   acha simbolo da libc
 *   FunctionDescriptor.of(ret, args)   assinatura em termos de layouts
 *   Arena.ofConfined()                 dona da memoria nativa; liberada no close()
 *   MemorySegment                      fatia de memoria com limites checados
 * Rodar com --enable-native-access=ALL-UNNAMED evita o aviso (o pom ja configura nos testes).
 */
public final class Ex10Java22 {

    private Ex10Java22() {}

    public record Ponto(int x, int y) {}

    // EXEMPLO RESOLVIDO ------------------------------------------------

    /** Chama strlen da biblioteca C. */
    public static long strlen(String s) throws Throwable {
        Linker linker = Linker.nativeLinker();
        MethodHandle h = linker.downcallHandle(
                linker.defaultLookup().find("strlen").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS));
        try (Arena arena = Arena.ofConfined()) {
            return (long) h.invokeExact(arena.allocateFrom(s));
        }
    }

    // EXERCICIOS -------------------------------------------------------

    /**
     * 10.1 Some os numeros validos da lista, ignorando os que nao sao numero.
     * Use catch (NumberFormatException _).
     */
    public static int somarValidos(List<String> textos) {
        int soma = 0;
        for (String t : textos) {
            try {
                soma += Integer.parseInt(t.strip());
            } catch (NumberFormatException _) {
                // ignorado de proposito
            }
        }
        return soma;
    }

    /**
     * 10.2 Quantos pontos estao sobre o eixo X (y == 0)? Use um record pattern com _ no x.
     */
    public static long noEixoX(List<Object> objetos) {
        return objetos.stream().filter(o -> o instanceof Ponto(_, int y) && y == 0).count();
    }

    /**
     * 10.3 Monte um mapa palavra -> tamanho; em chave repetida mantenha o primeiro valor.
     * Use _ no parametro nao usado da funcao de merge.
     */
    public static Map<String, Integer> tamanhos(List<String> palavras) {
        return palavras.stream().collect(Collectors.toMap(p -> p, String::length, (primeiro, _) -> primeiro));
    }

    /**
     * 10.4 FFM: chame a funcao C `abs(int)` da libc.
     * Dica: FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT) e (int) h.invokeExact(x)
     */
    public static int absNativo(int x) throws Throwable {
        Linker linker = Linker.nativeLinker();
        MethodHandle abs = linker.downcallHandle(
                linker.defaultLookup().find("abs").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT));
        return (int) abs.invokeExact(x);
    }

    /**
     * 10.5 FFM: aloque `n` longs fora do heap, preencha com os quadrados 1, 4, 9... e devolva a soma.
     * Dica: arena.allocate(ValueLayout.JAVA_LONG, n), setAtIndex / getAtIndex.
     */
    public static long somaDosQuadradosForaDoHeap(int n) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment seg = arena.allocate(ValueLayout.JAVA_LONG, n);
            for (int i = 0; i < n; i++) seg.setAtIndex(ValueLayout.JAVA_LONG, i, (long) (i + 1) * (i + 1));
            long soma = 0;
            for (int i = 0; i < n; i++) soma += seg.getAtIndex(ValueLayout.JAVA_LONG, i);
            return soma;
        }
    }
}
