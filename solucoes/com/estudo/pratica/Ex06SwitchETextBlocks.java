package com.estudo.pratica;

/**
 * EXERCICIO 06 - Switch expressions (14) e text blocks (15)
 *
 * Switch expression: usa "->", nao tem fall-through, DEVOLVE valor, aceita varios rotulos
 * (case SAB, DOM ->). Bloco com mais de uma linha devolve com yield. Sobre enum, se cobrir
 * todos os valores, nao precisa de default (e o compilador avisa se faltar algum).
 *
 * Text block: """ seguido de quebra de linha. A indentacao comum e removida.
 *   \ no fim da linha    junta com a proxima (sem \n)
 *   \s                   espaco que nao e removido
 *   .formatted(args)     igual a String.format
 */
public final class Ex06SwitchETextBlocks {

    private Ex06SwitchETextBlocks() {}

    public enum Status { NOVO, PAGO, ENVIADO, ENTREGUE, CANCELADO }

    // EXEMPLO RESOLVIDO ------------------------------------------------

    public static boolean podeCancelar(Status s) {
        return switch (s) {
            case NOVO, PAGO -> true;
            case ENVIADO, ENTREGUE, CANCELADO -> false;
            // sem default: se alguem criar Status.DEVOLVIDO, isto deixa de compilar
        };
    }

    // EXERCICIOS -------------------------------------------------------

    /**
     * 6.1 Proximo status do fluxo: NOVO->PAGO->ENVIADO->ENTREGUE.
     * ENTREGUE e CANCELADO lancam IllegalStateException("status final: X").
     * Use switch expression, sem default.
     */
    public static Status proximo(Status s) {
        return switch (s) {
            case NOVO -> Status.PAGO;
            case PAGO -> Status.ENVIADO;
            case ENVIADO -> Status.ENTREGUE;
            case ENTREGUE, CANCELADO -> throw new IllegalStateException("status final: " + s);
        };
    }

    /**
     * 6.2 Frete por regiao (sigla da UF). SP, RJ, MG, ES -> 10.0; PR, SC, RS -> 15.0;
     * qualquer outra -> 25.0, mas se o peso passar de 10 kg some 5.0 por kg extra (arredonde para cima).
     * Use um bloco com yield no caso default.
     */
    public static double frete(String uf, double pesoKg) {
        return switch (uf) {
            case "SP", "RJ", "MG", "ES" -> 10.0;
            case "PR", "SC", "RS" -> 15.0;
            default -> {
                double extra = pesoKg > 10 ? Math.ceil(pesoKg - 10) * 5.0 : 0;
                yield 25.0 + extra;
            }
        };
    }

    /**
     * 6.3 Monte o JSON abaixo com text block + formatted (sem quebra de linha no fim):
     * {
     *   "id": 7,
     *   "status": "PAGO"
     * }
     */
    public static String json(long id, Status status) {
        return """
                {
                  "id": %d,
                  "status": "%s"
                }""".formatted(id, status);
    }

    /**
     * 6.4 SQL em varias linhas no codigo, mas numa linha so no resultado:
     * "SELECT * FROM pedidos WHERE status = ? ORDER BY id"
     * Dica: \ no fim de cada linha do text block.
     */
    public static String sql() {
        return """
                SELECT * FROM pedidos \
                WHERE status = ? \
                ORDER BY id""";
    }
}
