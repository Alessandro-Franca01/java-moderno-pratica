package com.estudo.pratica;

import java.util.ArrayList;
import java.util.List;
import java.util.function.*;

/**
 * EXERCICIO 01 - Lambdas e interfaces funcionais (Java 8)
 *
 * Conceito: uma lambda e a implementacao de uma interface com UM metodo abstrato
 * (interface funcional). O pacote java.util.function traz as mais comuns:
 *
 *   Function<T, R>    T -> R          apply      ex.: String::length
 *   Predicate<T>      T -> boolean    test       ex.: s -> s.isBlank()
 *   Supplier<T>       () -> T         get        ex.: ArrayList::new
 *   Consumer<T>       T -> void       accept     ex.: System.out::println
 *   UnaryOperator<T>  T -> T          (Function com mesmo tipo)
 *   BinaryOperator<T> (T, T) -> T     ex.: Integer::sum
 *
 * Method reference e um atalho para uma lambda que so chama um metodo.
 * Function e Predicate tem metodos de composicao: andThen, compose, and, or, negate.
 */
public final class Ex01Lambdas {

    private Ex01Lambdas() {}

    // ------------------------------------------------------------------
    // EXEMPLO RESOLVIDO: leia, rode o teste, mude e veja o que acontece
    // ------------------------------------------------------------------

    /** Aplica uma regra (Predicate) e uma transformacao (Function) a uma lista. */
    public static List<String> filtrarETransformar(List<String> itens, Predicate<String> regra,
                                                   Function<String, String> transformacao) {
        List<String> resultado = new ArrayList<>();
        for (String item : itens) {
            if (regra.test(item)) {                       // Predicate.test
                resultado.add(transformacao.apply(item)); // Function.apply
            }
        }
        return resultado;
    }
    // Uso: filtrarETransformar(lista, s -> s.length() > 3, String::toUpperCase)

    // ------------------------------------------------------------------
    // EXERCICIOS
    // ------------------------------------------------------------------

    /**
     * 1.1 Devolva um Predicate que aceita strings que NAO estao em branco
     * e que comecam com a letra informada (ignorando maiusculas).
     * Dica: combine dois Predicates com and(). Predicate.not(String::isBlank) existe desde o 11.
     */
    public static Predicate<String> naoVazioEComecaCom(char letra) {
        Predicate<String> naoVazio = Predicate.not(String::isBlank);
        Predicate<String> comeca = s -> Character.toLowerCase(s.charAt(0)) == Character.toLowerCase(letra);
        return naoVazio.and(comeca); // and e "curto-circuito": se o primeiro falha, o segundo nem roda
    }

    /**
     * 1.2 Devolva uma Function que faz, NESTA ORDEM: strip(), toLowerCase() e troca espacos por "-".
     * Ex.: "  Ola Mundo " -> "ola-mundo"
     * Dica: Function.andThen encadeia da esquerda para a direita; compose faz o contrario.
     */
    public static Function<String, String> slug() {
        Function<String, String> strip = String::strip;
        return strip.andThen(String::toLowerCase).andThen(s -> s.replace(' ', '-'));
    }

    /**
     * 1.3 Aplique o desconto percentual sobre o valor usando uma BiFunction.
     * Ex.: desconto().apply(200.0, 10.0) == 180.0
     */
    public static BiFunction<Double, Double, Double> desconto() {
        return (valor, pct) -> valor * (1 - pct / 100);
    }

    /**
     * 1.4 Interface funcional propria. Implemente "repetir": devolve uma Operacao que aplica
     * a operacao recebida n vezes. Ex.: repetir(x -> x * 2, 3).aplicar(1) == 8
     */
    @FunctionalInterface
    public interface Operacao {
        int aplicar(int x);

        /** Default method: interfaces podem ter comportamento (Java 8). */
        default Operacao depois(Operacao outra) {
            return x -> outra.aplicar(aplicar(x));
        }
    }

    public static Operacao repetir(Operacao op, int n) {
        Operacao resultado = x -> x;          // identidade
        for (int i = 0; i < n; i++) resultado = resultado.depois(op);
        return resultado;
    }

    /**
     * 1.5 Supplier e "preguicoso": so executa quando get() e chamado.
     * Devolva o valor do cache se ele nao for null; senao, chame o supplier.
     * O teste confere que o supplier NAO e chamado quando ha cache.
     */
    public static String valorOuCalcula(String cache, Supplier<String> calculo) {
        return cache != null ? cache : calculo.get();
    }
}
