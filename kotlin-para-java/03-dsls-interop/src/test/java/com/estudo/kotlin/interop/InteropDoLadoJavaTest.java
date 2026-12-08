package com.estudo.kotlin.interop;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste escrito em JAVA testando código KOTLIN: prova de que dá para migrar
 * a produção primeiro e os testes depois (ou o contrário).
 */
class InteropDoLadoJavaTest {

    @Test
    void funcoesTopLevelComJvmName() {
        assertEquals(new BigDecimal("110.00"), Precos.aplicarImposto(new BigDecimal("100")));
    }

    @Test
    void companionComJvmStaticEConst() {
        assertEquals("Padrão", CatalogoKotlin.padrao().nome);
        assertEquals("2.0-kotlin", CatalogoKotlin.VERSAO);
    }

    @Test
    void throwsPermiteCatchDeCheckedException() {
        var catalogo = new CatalogoKotlin("X");
        assertThrows(IOException.class, () -> catalogo.exportar(" "));
    }

    @Test
    void listaKotlinChegaComoJavaUtilList() {
        List<String> produtos = CatalogoKotlin.padrao().getProdutos();
        assertEquals(2, produtos.size());
        // A List do Kotlin é somente-leitura só no Kotlin; no Java, listOf() devolve lista imutável de verdade:
        assertThrows(UnsupportedOperationException.class, () -> produtos.add("novo"));
    }
}
