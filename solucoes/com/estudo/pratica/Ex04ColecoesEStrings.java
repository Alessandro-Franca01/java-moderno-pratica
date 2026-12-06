package com.estudo.pratica;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * EXERCICIO 04 - Colecoes imutaveis, var e Strings (Java 9, 10, 11) + Sequenced (21)
 *
 *   List.of / Set.of / Map.of (9)   imutaveis; nao aceitam null; Set.of e Map.of rejeitam duplicata
 *   List.copyOf (10)                copia imutavel (se ja for imutavel, pode devolver a mesma)
 *   var (10)                        inferencia LOCAL; o tipo continua fixo em compilacao
 *   String (11): isBlank, strip, lines, repeat     String (12): indent, transform
 *   Sequenced (21): getFirst, getLast, addFirst, removeLast, reversed() (view)
 *
 * Pergunta classica: Collections.unmodifiableList(lista) e uma VIEW: se a lista original mudar,
 * a view mostra a mudanca. List.copyOf e uma COPIA.
 */
public final class Ex04ColecoesEStrings {

    private Ex04ColecoesEStrings() {}

    // EXEMPLO RESOLVIDO ------------------------------------------------

    public static Map<String, Object> viewVersusCopia() {
        var original = new ArrayList<>(List.of("a", "b"));      // var: ArrayList<String>
        var view = Collections.unmodifiableList(original);
        var copia = List.copyOf(original);
        original.add("c");
        return Map.of("view", view.size(), "copia", copia.size()); // view=3, copia=2
    }

    // EXERCICIOS -------------------------------------------------------

    /**
     * 4.1 Remova linhas em branco, tire espacos das pontas e devolva as linhas como lista imutavel.
     * Ex.: "  a \n\n  b\n   " -> [a, b]
     * Dica: lines(), strip, Predicate.not(String::isBlank), toList()
     */
    public static List<String> linhasLimpas(String texto) {
        return texto.lines().map(String::strip).filter(Predicate.not(String::isBlank)).toList();
    }

    /**
     * 4.2 Desenhe uma caixa em volta do texto. Ex.: "java" ->
     * +------+
     * | java |
     * +------+
     * (linhas separadas por "\n", sem quebra no fim). Dica: "-".repeat(n)
     */
    public static String caixa(String texto) {
        String borda = "+" + "-".repeat(texto.length() + 2) + "+";
        return borda + "\n| " + texto + " |\n" + borda;
    }

    /**
     * 4.3 Frequencia de cada letra (ignore espacos), ordenada por letra.
     * Ex.: "banana" -> {a=3, b=1, n=2}
     * Dica: var + TreeMap + merge(letra, 1, Integer::sum)
     */
    public static Map<Character, Integer> frequencia(String texto) {
        var mapa = new TreeMap<Character, Integer>();
        for (var c : texto.toCharArray()) {
            if (c != ' ') mapa.merge(c, 1, Integer::sum);
        }
        return mapa;
    }

    /**
     * 4.4 Historico dos ultimos `max` acessos, sem repetir, do MAIS RECENTE para o mais antigo.
     * Ex.: acessos [a, b, a, c, d], max 3 -> [d, c, a]
     * Dica: LinkedHashSet (Java 21 SequencedSet): remove + addLast, removeFirst quando passar do max,
     * e no fim reversed().
     */
    public static List<String> recentes(List<String> acessos, int max) {
        var hist = new LinkedHashSet<String>();
        for (String a : acessos) {
            hist.remove(a);          // se ja existia, sai da posicao antiga
            hist.addLast(a);         // Java 21
            if (hist.size() > max) hist.removeFirst();
        }
        return List.copyOf(hist.reversed());
    }

    /**
     * 4.5 Primeiro e ultimo elemento de uma lista como "primeiro..ultimo". Lista vazia -> "".
     * Use getFirst/getLast (Java 21).
     */
    public static String pontas(List<String> lista) {
        return lista.isEmpty() ? "" : lista.getFirst() + ".." + lista.getLast();
    }

    /**
     * 4.6 Agrupe palavras pelo tamanho num mapa IMUTAVEL. Ex.: [ab, c, de] -> {1=[c], 2=[ab, de]}
     * Dica: groupingBy + Map.copyOf, ou collectingAndThen(groupingBy(...), Map::copyOf)
     */
    public static Map<Integer, List<String>> porTamanho(List<String> palavras) {
        return palavras.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.groupingBy(String::length), Map::copyOf));
    }
}
