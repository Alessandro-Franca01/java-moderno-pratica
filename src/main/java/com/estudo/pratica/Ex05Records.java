package com.estudo.pratica;

import java.util.List;
import java.util.Objects;

/**
 * EXERCICIO 05 - Records (Java 16)
 *
 * record Ponto(int x, int y) {} gera: campos private final, construtor canonico,
 * acessores x() e y() (sem "get"), equals/hashCode/toString por valor.
 *
 * Construtor COMPACTO: valida e normaliza sem repetir os parametros:
 *     record Email(String valor) { Email { valor = valor.toLowerCase(); } }
 *
 * Records podem ter metodos, metodos estaticos, implementar interfaces e ser genericos.
 * Nao podem estender classe nem ter campos de instancia extras.
 * Imutabilidade RASA: uma List dentro do record pode ser alterada se nao for copiada.
 */
public final class Ex05Records {

    private Ex05Records() {}

    // EXEMPLO RESOLVIDO ------------------------------------------------

    /** Record com validacao e "wither" (copia com um campo trocado). */
    public record Produto(String nome, double preco) {
        public Produto {
            Objects.requireNonNull(nome, "nome");
            if (preco < 0) throw new IllegalArgumentException("preco negativo");
        }

        public Produto comPreco(double novo) {
            return new Produto(nome, novo);
        }
    }

    // EXERCICIOS -------------------------------------------------------

    /**
     * 5.1 Email: no construtor compacto, rejeite null ou valor sem "@" com IllegalArgumentException
     * e normalize para minusculas e sem espacos nas pontas.
     * Implemente tambem dominio(): a parte depois do "@".
     */
    public record Email(String valor) {
        public Email {
            // TODO: implemente aqui
        }

        public String dominio() {
            // TODO: implemente aqui
            throw new UnsupportedOperationException("TODO");
        }
    }

    /**
     * 5.2 Periodo de datas em dias (inteiros). Rejeite fim < inicio.
     * contem(d): inicio <= d <= fim.  sobrepoe(outro): os dois periodos tem algum dia em comum.
     */
    public record Intervalo(int inicio, int fim) {
        public Intervalo {
            // TODO: implemente aqui
        }

        public boolean contem(int d) {
            // TODO: implemente aqui
            throw new UnsupportedOperationException("TODO");
        }

        public boolean sobrepoe(Intervalo outro) {
            // TODO: implemente aqui
            throw new UnsupportedOperationException("TODO");
        }
    }

    /**
     * 5.3 Imutabilidade rasa: garanta que alterar a lista ORIGINAL depois de criar o Carrinho
     * nao altere o carrinho, e que a lista do carrinho nao possa ser alterada.
     * Dica: List.copyOf no construtor compacto.
     * Implemente total(): soma dos precos.
     */
    public record Carrinho(List<Produto> itens) {
        public Carrinho {
            // TODO: implemente aqui
        }

        public double total() {
            // TODO: implemente aqui
            throw new UnsupportedOperationException("TODO");
        }
    }

    /**
     * 5.4 Record generico. Par<A, B> com um metodo invertido() que devolve Par<B, A>.
     */
    public record Par<A, B>(A primeiro, B segundo) {
        public Par<B, A> invertido() {
            // TODO: implemente aqui
            throw new UnsupportedOperationException("TODO");
        }
    }

    /**
     * 5.5 Record local: dentro do metodo, declare um record temporario para ordenar
     * os produtos pelo preco com desconto de 10% e devolva os nomes nessa ordem (do mais barato).
     * (Aqui o record local e so para praticar a sintaxe: record Linha(String nome, double comDesconto) {})
     */
    public static List<String> nomesPorPrecoComDesconto(List<Produto> produtos) {
        // TODO: implemente aqui
        throw new UnsupportedOperationException("TODO");
    }
}
