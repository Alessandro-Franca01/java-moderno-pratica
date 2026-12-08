package com.estudo.kotlin.interop.legado;

import com.estudo.kotlin.interop.CatalogoKotlin;
import com.estudo.kotlin.interop.Precos;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Código Java (ainda não migrado) usando classes Kotlin novas.
 * Compila no mesmo módulo: o Gradle compila o Kotlin primeiro e o javac enxerga o resultado.
 */
public class UsoNoJava {

    public static String demonstrar() {
        BigDecimal comImpostoPadrao = Precos.aplicarImposto(new BigDecimal("100"));          // @JvmOverloads
        BigDecimal comImposto5 = Precos.aplicarImposto(new BigDecimal("100"), new BigDecimal("0.05"));

        CatalogoKotlin padrao = CatalogoKotlin.padrao();                 // @JvmStatic
        CatalogoKotlin vazio = new CatalogoKotlin("Vazio");              // @JvmOverloads no construtor
        String versao = CatalogoKotlin.VERSAO;                            // const val
        String nome = padrao.nome;                                        // @JvmField
        boolean ativo = vazio.isAtivo();                                  // var Boolean -> isAtivo()
        String semStatic = CatalogoKotlin.Companion.semJvmStatic();
        List<String> achados = padrao.buscar(null);                       // String? aceita null

        String exportacao;
        try {
            exportacao = padrao.exportar("arquivo.csv");                  // @Throws permite o catch
        } catch (IOException e) {
            exportacao = "erro: " + e.getMessage();
        }

        return String.join(" | ", comImpostoPadrao.toPlainString(), comImposto5.toPlainString(), versao, nome,
                String.valueOf(ativo), String.valueOf(achados.size()), exportacao, semStatic.substring(0, 5));
    }

    /** Passar null para parâmetro Kotlin não nulo: o Kotlin valida na entrada e lança NPE com o nome do parâmetro. */
    @SuppressWarnings("DataFlowIssue")
    public static String passarNullParaKotlin() {
        try {
            new CatalogoKotlin(null);
            return "não lançou";
        } catch (NullPointerException e) {
            return e.getMessage();
        }
    }
}
