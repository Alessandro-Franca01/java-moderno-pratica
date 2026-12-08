package com.estudo.kotlin.fundamentos.exercicios

import java.math.BigDecimal

/*
 * EXERCÍCIOS DO MÓDULO 01 - "migre este Java para Kotlin"
 * ========================================================
 * Cada exercício mostra o código Java original no comentário. Reescreva em Kotlin
 * idiomático no lugar do TODO(). Teste com:
 *     ./gradlew :01-fundamentos:exercicios
 * Gabarito: pasta solucoes/ (ou rode com -Psolucoes para ver tudo verde).
 */

// 1.1 ------------------------------------------------------------------------
// JAVA:
//   public static String nomeExibicao(String nome, String apelido) {
//       if (apelido != null && !apelido.isBlank()) return apelido;
//       return nome != null ? nome : "anônimo";
//   }
// Dica: ?.takeIf { }, ?: encadeado.
fun nomeExibicao(nome: String?, apelido: String?): String =
    apelido?.takeIf { it.isNotBlank() } ?: nome ?: "anônimo"

// 1.2 ------------------------------------------------------------------------
// A data class Livro abaixo substitui este Java com Lombok (já está pronta, só leia):
//   @Value @Builder public class Livro { String titulo; String autor; int ano; @Builder.Default boolean disponivel = true; }
data class Livro(val titulo: String, val autor: String, val ano: Int, val disponivel: Boolean = true)

// Agora migre o parser:
// JAVA:
//   public static Optional<Livro> deCsv(String linha) {
//       String[] p = linha.split(";");
//       if (p.length != 3) return Optional.empty();
//       try { return Optional.of(new Livro(p[0].trim(), p[1].trim(), Integer.parseInt(p[2].trim()), true)); }
//       catch (NumberFormatException e) { return Optional.empty(); }
//   }
// Em Kotlin: devolva Livro? (null no lugar de Optional.empty). Dicas: destructuring, toIntOrNull.
fun livroDeCsv(linha: String): Livro? {
    val partes = linha.split(";").map { it.trim() }
    if (partes.size != 3) return null
    val (titulo, autor, anoTexto) = partes
    val ano = anoTexto.toIntOrNull() ?: return null
    return Livro(titulo, autor, ano)
}

// 1.3 ------------------------------------------------------------------------
// JAVA:
//   Livro emprestado = new Livro(l.getTitulo(), l.getAutor(), l.getAno(), false);
// Use copy.
fun emprestar(livro: Livro): Livro =
    livro.copy(disponivel = false)

// 1.4 ------------------------------------------------------------------------
// JAVA:
//   livros.stream().filter(Livro::isDisponivel)
//       .collect(Collectors.groupingBy(Livro::getAutor, TreeMap::new,
//                Collectors.mapping(Livro::getTitulo, Collectors.toList())));
// Devolva o Map ordenado por autor (dica: toSortedMap()).
fun titulosDisponiveisPorAutor(livros: List<Livro>): Map<String, List<String>> =
    livros.filter { it.disponivel }
        .groupBy({ it.autor }, { it.titulo })
        .toSortedMap()

// 1.5 ------------------------------------------------------------------------
// JAVA:
//   public static String decada(int ano) {
//       if (ano < 1900) return "antigo";
//       else if (ano < 2000) return "século XX";
//       else if (ano <= 2009) return "anos 2000";
//       else return "recente";
//   }
// Use when (com faixas: in 2000..2009).
fun decada(ano: Int): String =
    when (ano) {
        in Int.MIN_VALUE..<1900 -> "antigo"
        in 1900..<2000 -> "século XX"
        in 2000..2009 -> "anos 2000"
        else -> "recente"
    }

// 1.6 ------------------------------------------------------------------------
// JAVA:
//   public final class TextoUtils { public static int contarVogais(String s) { ... } }
// Em Kotlin vira EXTENSION FUNCTION de String: "kotlin".contarVogais() == 2
// Considere vogais com e sem acento (aeiouáéíóúâêôãõ), maiúsculas ou minúsculas.
fun String.contarVogais(): Int =
    count { it.lowercaseChar() in "aeiouáéíóúâêôãõ" }

// 1.7 ------------------------------------------------------------------------
// JAVA 21:
//   sealed interface Forma permits Circulo, Retangulo {}
//   record Circulo(double raio) implements Forma {}
//   record Retangulo(double largura, double altura) implements Forma {}
//   static double area(Forma f) { return switch (f) { case Circulo c -> PI*r*r; case Retangulo r -> l*a; }; }
// A hierarquia já está migrada abaixo. Escreva area com when exaustivo (sem else).
sealed interface Forma
data class Circulo(val raio: Double) : Forma
data class Retangulo(val largura: Double, val altura: Double) : Forma

fun area(forma: Forma): Double =
    when (forma) {
        is Circulo -> Math.PI * forma.raio * forma.raio
        is Retangulo -> forma.largura * forma.altura
    }

// 1.8 ------------------------------------------------------------------------
// JAVA:
//   Map<Boolean, Long> r = numeros.stream().collect(partitioningBy(n -> n % 2 == 0, counting()));
//   return "pares=" + r.get(true) + ", impares=" + r.get(false);
// Use partition + destructuring.
fun resumoParImpar(numeros: List<Int>): String =
    numeros.partition { it % 2 == 0 }.let { (pares, impares) -> "pares=${pares.size}, impares=${impares.size}" }

// 1.9 ------------------------------------------------------------------------
// JAVA:
//   HttpRequest req = HttpRequest.newBuilder().uri(...).header("Accept","json").timeout(...).build();
// Aqui não há builder: configure a classe Requisicao com apply, preenchendo
// url = o parâmetro, metodo = "POST" e cabecalhos["Accept"] = "application/json".
class Requisicao {
    var url: String = ""
    var metodo: String = "GET"
    val cabecalhos: MutableMap<String, String> = mutableMapOf()
}

fun novaRequisicaoPost(url: String): Requisicao =
    Requisicao().apply {
        this.url = url
        metodo = "POST"
        cabecalhos["Accept"] = "application/json"
    }

// 1.10 -----------------------------------------------------------------------
// JAVA:
//   BigDecimal total = BigDecimal.ZERO;
//   for (Item i : itens) total = total.add(i.preco().multiply(BigDecimal.valueOf(i.qtd())));
//   return total;
// Use sumOf e os operadores aritméticos de BigDecimal.
data class Item(val preco: BigDecimal, val qtd: Int)

fun totalDoCarrinho(itens: List<Item>): BigDecimal =
    itens.sumOf { it.preco * it.qtd.toBigDecimal() }
