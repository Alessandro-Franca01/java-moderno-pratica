package com.estudo.java;

import com.estudo.java.java11.Java9a11;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

class Java9a11Test {

    @Test
    void fabricasSaoImutaveisENaoAceitamNull() {
        var mapa = Java9a11.fabricas();
        assertThatThrownBy(() -> mapa.get("frutas").add("uva")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> List.of("a", null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void takeWhileParaNoPrimeiroQueFalha() {
        assertThat(Java9a11.ateOPrimeiroNegativo(List.of(3, 1, -2, 5))).containsExactly(3, 1);
        assertThat(Java9a11.potenciasDeDoisAte(20)).containsExactly(1, 2, 4, 8, 16);
    }

    @Test
    void optionalOrEStream() {
        assertThat(Java9a11.configuracao(Optional.empty(), Optional.of("env"))).isEqualTo("env");
        assertThat(Java9a11.configuracao(Optional.empty(), Optional.empty())).isEqualTo("padrao");
        assertThat(Java9a11.presentes(List.of(Optional.of("a"), Optional.empty(), Optional.of("b"))))
                .containsExactly("a", "b");
    }

    @Test
    void privateMethodEmInterface() {
        assertThat(new Java9a11.Formatador() {}.moeda(12.5)).isEqualTo("R$ 12.50");
    }

    @Test
    void varEStrings() {
        assertThat(Java9a11.contarLetras("banana")).containsEntry("a", 3).containsEntry("n", 2);
        assertThat(Java9a11.linhasUteis("  a \n\n   \n b  ")).containsExactly("a", "b");
        assertThat(Java9a11.moldura("java")).isEqualTo("+------+");
        assertThat(Java9a11.somaDosTamanhos(List.of("ab", "cde"))).isEqualTo(5);
    }

    @Test
    void filesReadStringWriteString(@TempDir Path dir) throws Exception {
        assertThat(Java9a11.ecoEmArquivo(dir, "olá")).isEqualTo("olá");
    }

    @Test
    void httpClientContraServidorLocal() throws Exception {
        // O proprio JDK tem um servidor HTTP simples (com.sun.net.httpserver)
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/ping", ex -> {
            byte[] body = "{\"ok\":true}".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, body.length);
            try (var os = ex.getResponseBody()) { os.write(body); }
        });
        server.start();
        try {
            URI uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/ping");
            assertThat(Java9a11.buscar(uri).join()).isEqualTo("200 {\"ok\":true}");
        } finally {
            server.stop(0);
        }
    }
}
