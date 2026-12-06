package com.estudo.java.avancado;

import java.util.*;
import java.util.function.Function;

/** Generics alem do basico: PECS, bounded types, metodos genericos e type erasure. */
public final class Generics {

    private Generics() {}

    /**
     * PECS: Producer Extends, Consumer Super.
     * origem PRODUZ T (so leio) -> ? extends T. destino CONSOME T (so escrevo) -> ? super T.
     * Assim da para copiar List<Integer> para List<Number> ou List<Object>.
     */
    public static <T> void copiar(List<? extends T> origem, List<? super T> destino) {
        for (T item : origem) destino.add(item);
    }

    /** Bound recursivo: T precisa ser comparavel com ele mesmo (ou com um supertipo). Igual ao Collections.max. */
    public static <T extends Comparable<? super T>> T maior(Collection<? extends T> itens) {
        Iterator<? extends T> it = itens.iterator();
        T melhor = it.next();
        while (it.hasNext()) {
            T atual = it.next();
            if (atual.compareTo(melhor) > 0) melhor = atual;
        }
        return melhor;
    }

    /** Soma qualquer lista de numeros: List<Integer>, List<Double>... (List<Number> nao aceitaria List<Integer>). */
    public static double somar(List<? extends Number> numeros) {
        return numeros.stream().mapToDouble(Number::doubleValue).sum();
    }

    /** Type token: por causa do erasure, o T some em runtime; quem precisa do tipo recebe Class<T>. */
    public static <T> List<T> filtrarPorTipo(List<?> itens, Class<T> tipo) {
        return itens.stream().filter(tipo::isInstance).map(tipo::cast).toList();
    }

    /** Container generico tipado por chave (padrao "typesafe heterogeneous container", Effective Java). */
    public static final class Contexto {
        private final Map<Class<?>, Object> valores = new HashMap<>();

        public <T> Contexto com(Class<T> tipo, T valor) {
            valores.put(tipo, valor);
            return this;
        }

        public <T> Optional<T> pegar(Class<T> tipo) {
            return Optional.ofNullable(tipo.cast(valores.get(tipo)));
        }
    }

    /** Resultado generico estilo Either com sealed + records: sucesso ou erro, sem excecao. */
    public sealed interface Resultado<T> {
        record Ok<T>(T valor) implements Resultado<T> {}
        record Erro<T>(String mensagem) implements Resultado<T> {}

        default <R> Resultado<R> map(Function<? super T, ? extends R> f) {
            return switch (this) {
                case Ok<T>(var v) -> new Ok<>(f.apply(v));
                case Erro<T>(var msg) -> new Erro<>(msg);
            };
        }
    }

    public static Resultado<Integer> parse(String s) {
        try {
            return new Resultado.Ok<>(Integer.parseInt(s));
        } catch (NumberFormatException e) {
            return new Resultado.Erro<>("nao e numero: " + s);
        }
    }
}
