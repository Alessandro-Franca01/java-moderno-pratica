package com.estudo.kotlin.interop.legado;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Código Java SEM anotações de nulidade. O Kotlin enxerga os retornos como
 * "platform type" (String!): ele não sabe se pode ser null e deixa por SUA conta.
 * É aqui que NPEs ainda acontecem em projetos Kotlin.
 */
public class SistemaAntigo {

    /** Pode devolver null, mas nada no tipo avisa. */
    public String buscarCodigoFiscal(long clienteId) {
        return clienteId % 2 == 0 ? "CF-" + clienteId : null;
    }

    /** Lista mutável do Java: o Kotlin vê como (Mutable)List<String!>!. */
    public List<String> listarRegioes() {
        return new ArrayList<>(List.of("NE", "SE", "S"));
    }

    /** Checked exception: em Kotlin ninguém é obrigado a tratar. */
    public String lerConfiguracao(String chave) throws IOException {
        if (chave.isBlank()) throw new IOException("chave vazia");
        return "valor de " + chave;
    }

    /** Interface funcional Java (SAM): uma lambda Kotlin serve. */
    public interface Notificador {
        void enviar(String destino, String mensagem);
    }

    public int notificarTodos(List<String> destinos, Notificador notificador) {
        destinos.forEach(d -> notificador.enviar(d, "Olá " + d));
        return destinos.size();
    }

    /** Static em Java: chamado em Kotlin como SistemaAntigo.versao(). */
    public static String versao() { return "1.0-legado"; }
}
