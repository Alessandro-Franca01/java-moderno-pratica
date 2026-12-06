package com.estudo.pratica;

import java.util.List;

/**
 * EXERCICIO 07 - Sealed (17), pattern matching (16/21) e record patterns (21)
 *
 *   sealed interface Forma permits Circulo, Retangulo {}    hierarquia FECHADA
 *   if (o instanceof String s)                              teste + cast juntos (16)
 *   switch (forma) { case Circulo c -> ...; }               pattern no switch (21)
 *   case Retangulo(double l, double a) -> ...               record pattern: desmonta o record
 *   case Circulo c when c.raio() > 10 -> ...                guarda
 *   case null -> ...                                        switch pode tratar null (21)
 *
 * Sobre um tipo sealed, o switch e EXAUSTIVO sem default. Criou um subtipo novo? O codigo para
 * de compilar onde precisa tratar. Esse trio (sealed + record + switch) e o
 * "Data-Oriented Programming" do Java moderno.
 */
public final class Ex07SealedEPatterns {

    private Ex07SealedEPatterns() {}

    public sealed interface Forma permits Circulo, Retangulo, Triangulo {}
    public record Circulo(double raio) implements Forma {}
    public record Retangulo(double largura, double altura) implements Forma {}
    public record Triangulo(double base, double altura) implements Forma {}

    // EXEMPLO RESOLVIDO ------------------------------------------------

    public static double area(Forma f) {
        return switch (f) {
            case Circulo c -> Math.PI * c.raio() * c.raio();
            case Retangulo(double l, double a) -> l * a;          // record pattern
            case Triangulo(var b, var a) -> b * a / 2;            // var tambem funciona
        };
    }

    // EXERCICIOS -------------------------------------------------------

    /**
     * 7.1 Descreva a forma:
     *   Retangulo com largura == altura    -> "quadrado L"   (ex.: "quadrado 2.0")
     *   outro Retangulo                    -> "retangulo LxA"
     *   Circulo com raio > 10              -> "circulo grande"
     *   outro Circulo                      -> "circulo"
     *   Triangulo                          -> "triangulo"
     * Use switch com record patterns e guardas (when). Sem default.
     */
    public static String descrever(Forma f) {
        return switch (f) {
            case Retangulo(double l, double a) when l == a -> "quadrado " + l;
            case Retangulo(double l, double a) -> "retangulo " + l + "x" + a;
            case Circulo c when c.raio() > 10 -> "circulo grande";
            case Circulo c -> "circulo";
            case Triangulo t -> "triangulo";
        };
    }

    /**
     * 7.2 Formate qualquer objeto:
     *   null -> "nulo";  Integer > 0 -> "positivo";  outro Integer -> "inteiro";
     *   String vazia -> "texto vazio";  outra String -> "texto: <valor>";
     *   List -> "lista com N";  qualquer outro -> nome simples da classe.
     * Dica: switch (o) com case null, guardas e default.
     */
    public static String formatar(Object o) {
        return switch (o) {
            case null -> "nulo";
            case Integer i when i > 0 -> "positivo";
            case Integer i -> "inteiro";
            case String s when s.isEmpty() -> "texto vazio";
            case String s -> "texto: " + s;
            case List<?> l -> "lista com " + l.size();
            default -> o.getClass().getSimpleName();
        };
    }

    /**
     * 7.3 Expressoes aritmeticas como arvore de records. Implemente avaliar com switch exaustivo.
     * Ex.: new Soma(new Num(2), new Mult(new Num(3), new Num(4))) -> 14
     */
    public sealed interface Expr permits Num, Soma, Mult, Neg {}
    public record Num(int valor) implements Expr {}
    public record Soma(Expr esq, Expr dir) implements Expr {}
    public record Mult(Expr esq, Expr dir) implements Expr {}
    public record Neg(Expr e) implements Expr {}

    public static int avaliar(Expr e) {
        return switch (e) {
            case Num(int v) -> v;
            case Soma(Expr a, Expr b) -> avaliar(a) + avaliar(b);
            case Mult(Expr a, Expr b) -> avaliar(a) * avaliar(b);
            case Neg(Expr x) -> -avaliar(x);
        };
    }

    /**
     * 7.4 Simplifique: Mult por Num(0) vira Num(0); Mult por Num(1) vira o outro lado;
     * Soma com Num(0) vira o outro lado; Neg(Neg(x)) vira x. Aplique recursivamente nos filhos primeiro.
     * Dica: record patterns ANINHADOS, ex.: case Neg(Neg(var x)) -> ...
     */
    public static Expr simplificar(Expr e) {
        return switch (e) {
            case Num n -> n;
            case Neg(Neg(var x)) -> simplificar(x);
            case Neg(var x) -> new Neg(simplificar(x));
            case Soma(var a, var b) -> {
                Expr sa = simplificar(a), sb = simplificar(b);
                if (sa instanceof Num(int v) && v == 0) yield sb;
                if (sb instanceof Num(int v) && v == 0) yield sa;
                yield new Soma(sa, sb);
            }
            case Mult(var a, var b) -> {
                Expr sa = simplificar(a), sb = simplificar(b);
                if (sa instanceof Num(int v) && v == 0 || sb instanceof Num(int w) && w == 0) yield new Num(0);
                if (sa instanceof Num(int v) && v == 1) yield sb;
                if (sb instanceof Num(int v) && v == 1) yield sa;
                yield new Mult(sa, sb);
            }
        };
    }
}
