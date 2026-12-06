package com.estudo.java.java11;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Java 9, 10 e 11 (LTS, 2018). */
public final class Java9a11 {

    private Java9a11() {}

    // ---------- Java 9 ----------

    /** Fabricas imutaveis: nao aceitam null e lancam UnsupportedOperationException ao alterar. */
    public static Map<String, List<String>> fabricas() {
        return Map.of(
                "frutas", List.of("maca", "banana"),
                "cores", List.of("azul"));
    }

    /** takeWhile/dropWhile param no primeiro elemento que falha (diferente de filter). */
    public static List<Integer> ateOPrimeiroNegativo(List<Integer> numeros) {
        return numeros.stream().takeWhile(n -> n >= 0).collect(Collectors.toList());
    }

    /** iterate com condicao de parada: o "for" em forma de stream. */
    public static List<Integer> potenciasDeDoisAte(int limite) {
        return Stream.iterate(1, n -> n <= limite, n -> n * 2).collect(Collectors.toList());
    }

    /** Optional.or (9), ifPresentOrElse (9), stream (9), isEmpty (11). */
    public static String configuracao(Optional<String> doArquivo, Optional<String> doAmbiente) {
        return doArquivo.or(() -> doAmbiente).orElse("padrao");
    }

    /** Optional.stream() deixa filtrar uma lista de Optionals sem if. */
    public static List<String> presentes(List<Optional<String>> valores) {
        return valores.stream().flatMap(Optional::stream).collect(Collectors.toList());
    }

    /** Metodos private em interface (9): compartilhar codigo entre defaults sem expor. */
    public interface Formatador {
        default String moeda(double v) { return prefixo() + String.format(Locale.ROOT, "%.2f", v); }
        default String negrito(String s) { return "**" + s + "**"; }
        private String prefixo() { return "R$ "; }
    }

    // ---------- Java 10 ----------

    /** var: inferencia LOCAL. O tipo continua estatico; so nao precisa repetir. */
    public static Map<String, Integer> contarLetras(String texto) {
        var contagem = new TreeMap<String, Integer>();          // TreeMap<String,Integer>
        for (var c : texto.replace(" ", "").split("")) {         // String
            contagem.merge(c, 1, Integer::sum);
        }
        var copia = Map.copyOf(contagem);                        // copyOf (10): copia imutavel
        return new TreeMap<>(copia);
    }

    // ---------- Java 11 ----------

    /** Novos metodos de String: isBlank, strip (Unicode-aware), lines, repeat. */
    public static List<String> linhasUteis(String texto) {
        return texto.lines()
                .map(String::strip)
                .filter(Predicate.not(String::isBlank))   // Predicate.not (11)
                .collect(Collectors.toUnmodifiableList()); // (10)
    }

    public static String moldura(String s) {
        return "+" + "-".repeat(s.length() + 2) + "+";
    }

    /** var em parametro de lambda (11): util para colocar anotacao, ex. (@NonNull var x) -> ... */
    public static int somaDosTamanhos(List<String> palavras) {
        return palavras.stream().mapToInt((var p) -> p.length()).sum();
    }

    /** Files.writeString/readString (11). */
    public static String ecoEmArquivo(Path dir, String conteudo) throws IOException {
        Path arquivo = Files.writeString(dir.resolve("eco.txt"), conteudo);
        return Files.readString(arquivo);
    }

    /** HttpClient (11): HTTP/2, sincrono ou assincrono, sem dependencia externa. */
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static CompletableFuture<String> buscar(URI uri) {
        HttpRequest req = HttpRequest.newBuilder(uri)
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(resp -> resp.statusCode() + " " + resp.body());
    }

    public static void main(String[] args) {
        System.out.println("fabricas = " + fabricas());
        System.out.println("takeWhile = " + ateOPrimeiroNegativo(List.of(3, 1, -2, 5)));
        System.out.println("iterate = " + potenciasDeDoisAte(100));
        System.out.println("or = " + configuracao(Optional.empty(), Optional.of("env")));
        System.out.println("moeda = " + new Formatador() {}.moeda(12.5));
        System.out.println("var = " + contarLetras("banana"));
        System.out.println("lines = " + linhasUteis("  a \n\n   \n b  "));
        System.out.println(moldura("java") );
    }
}
