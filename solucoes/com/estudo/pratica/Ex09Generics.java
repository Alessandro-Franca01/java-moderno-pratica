package com.estudo.pratica;

import java.util.*;
import java.util.function.Function;

/**
 * EXERCICIO 09 - Generics avancado
 *
 * INVARIANCIA: List<Integer> NAO e List<Number>. Por isso existem wildcards.
 * PECS (Producer Extends, Consumer Super):
 *   so LE da colecao (ela produz T)        -> List<? extends T>
 *   so ESCREVE na colecao (ela consome T)  -> List<? super T>
 * Bound:  <T extends Comparable<? super T>>   T comparavel com ele mesmo ou com um supertipo
 * Erasure: o T some em runtime. Nada de new T(), T.class ou instanceof List<String>.
 *          Quem precisa do tipo recebe Class<T> (type token).
 */
public final class Ex09Generics {

    private Ex09Generics() {}

    // EXEMPLO RESOLVIDO ------------------------------------------------

    /** Soma qualquer lista de numeros (Integer, Double, Long...). */
    public static double somar(Collection<? extends Number> numeros) {
        double total = 0;
        for (Number n : numeros) total += n.doubleValue(); // ler e seguro: tudo e Number
        // numeros.add(1);  // NAO compila: nao sabemos se e lista de Integer, Double...
        return total;
    }

    // EXERCICIOS -------------------------------------------------------

    /**
     * 9.1 Copie todos os itens de `origem` para `destino`. Precisa aceitar copiar
     * List<Integer> para List<Number> e para List<Object>. Escreva a assinatura com PECS.
     * (A assinatura ja esta pronta: implemente o corpo.)
     */
    public static <T> void copiar(Collection<? extends T> origem, Collection<? super T> destino) {
        for (T item : origem) destino.add(item);
    }

    /**
     * 9.2 Maior elemento de uma colecao nao vazia (sem usar Collections.max).
     * Repare na assinatura: o "? super T" e o que deixa LocalDate funcionar
     * (LocalDate implementa Comparable<ChronoLocalDate>, nao Comparable<LocalDate>).
     */
    public static <T extends Comparable<? super T>> T maior(Collection<? extends T> itens) {
        Iterator<? extends T> it = itens.iterator();
        T melhor = it.next();
        while (it.hasNext()) {
            T atual = it.next();
            if (atual.compareTo(melhor) > 0) melhor = atual;
        }
        return melhor;
    }

    /**
     * 9.3 Filtre da lista mista so os elementos do tipo pedido, ja com o tipo certo.
     * Ex.: filtrar([1, "a", 2], Integer.class) -> [1, 2] como List<Integer>
     * Dica: tipo.isInstance e tipo.cast (type token).
     */
    public static <T> List<T> filtrar(List<?> itens, Class<T> tipo) {
        return itens.stream().filter(tipo::isInstance).map(tipo::cast).toList();
    }

    /**
     * 9.4 Agrupe por uma chave qualquer, com metodo generico em dois tipos.
     * Ex.: agrupar([ana, bia, carlos], String::length) -> {3=[ana, bia], 6=[carlos]}
     * Devolva um LinkedHashMap preservando a ordem de primeira aparicao da chave.
     */
    public static <T, K> Map<K, List<T>> agrupar(Collection<? extends T> itens, Function<? super T, ? extends K> chave) {
        Map<K, List<T>> mapa = new LinkedHashMap<>();
        for (T item : itens) mapa.computeIfAbsent(chave.apply(item), k -> new ArrayList<>()).add(item);
        return mapa;
    }

    /**
     * 9.5 Pilha generica simples. Implemente empilhar, desempilhar (Optional vazio se vazia)
     * e empilharTodos usando PECS: deve aceitar uma List<Integer> numa Pilha<Number>.
     */
    public static final class Pilha<E> {
        private final Deque<E> itens = new ArrayDeque<>();

        public void empilhar(E e) {
            itens.push(e);
        }

        public Optional<E> desempilhar() {
            return Optional.ofNullable(itens.poll());
        }

        public void empilharTodos(Iterable<? extends E> fonte) {
            for (E e : fonte) empilhar(e);
        }

        public int tamanho() {
            return itens.size();
        }
    }
}
