package com.estudo.pratica;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * EXERCICIO 03 - Optional e java.time (Java 8, com extras do 9 e 11)
 *
 * Optional: use como RETORNO de metodo que pode nao ter valor.
 *   Evite: if (opt.isPresent()) opt.get()        Prefira: opt.map(...).orElse(...)
 *   orElse(x)      x e calculado SEMPRE           orElseGet(() -> x) so quando vazio
 *   orElseThrow()  lanca NoSuchElementException   or(() -> outroOptional) (Java 9)
 *   Nao use Optional como campo, parametro ou dentro de colecao.
 *
 * java.time: tudo imutavel (cada operacao devolve um objeto novo).
 *   LocalDate / LocalTime / LocalDateTime  sem fuso (data de aniversario, horario de loja)
 *   ZonedDateTime / OffsetDateTime         com fuso/offset
 *   Instant                                ponto na linha do tempo em UTC (logs, banco)
 *   Period (anos/meses/dias)  x  Duration (horas/min/seg)
 */
public final class Ex03OptionalETime {

    private Ex03OptionalETime() {}

    // EXEMPLO RESOLVIDO ------------------------------------------------

    /** Busca a cidade do cliente; qualquer etapa pode estar ausente. */
    public static String cidadeDoCliente(Map<String, Map<String, String>> cadastro, String cliente) {
        return Optional.ofNullable(cadastro.get(cliente))   // pode nao existir o cliente
                .map(dados -> dados.get("cidade"))           // map devolve vazio se der null
                .filter(c -> !c.isBlank())
                .orElse("sem cidade");
    }

    // EXERCICIOS -------------------------------------------------------

    /**
     * 3.1 Ache o primeiro pedido do cliente e devolva o valor dele com 10% de desconto.
     * Se nao houver pedido, Optional vazio.
     */
    public static Optional<Double> primeiroPedidoComDesconto(List<Pedido> pedidos, String cliente) {
        return pedidos.stream()
                .filter(p -> p.cliente().equals(cliente))
                .findFirst()
                .map(p -> p.valor() * 0.9);
    }

    /**
     * 3.2 Busque o pedido pelo id ou lance IllegalArgumentException("pedido X nao existe").
     * Dica: orElseThrow(() -> new ...)
     */
    public static Pedido pedidoOuErro(List<Pedido> pedidos, long id) {
        return pedidos.stream()
                .filter(p -> p.id() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("pedido " + id + " nao existe"));
    }

    /**
     * 3.3 Configuracao em camadas: use o valor do argumento; se vazio, o da variavel de ambiente;
     * se vazio, "8080". Dica: Optional.or (Java 9).
     */
    public static String porta(Optional<String> argumento, Optional<String> ambiente) {
        return argumento.or(() -> ambiente).orElse("8080");
    }

    /**
     * 3.4 Idade completa em anos na data `hoje`. Dica: Period.between(nascimento, hoje).getYears()
     */
    public static int idade(LocalDate nascimento, LocalDate hoje) {
        return Period.between(nascimento, hoje).getYears();
    }

    /**
     * 3.5 Vencimento de boleto: `dias` dias corridos depois da emissao; se cair em sabado ou
     * domingo, passa para a segunda-feira seguinte.
     * Dica: plusDays, getDayOfWeek, TemporalAdjusters.next(DayOfWeek.MONDAY)
     */
    public static LocalDate vencimento(LocalDate emissao, int dias) {
        LocalDate v = emissao.plusDays(dias);
        DayOfWeek d = v.getDayOfWeek();
        return (d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY)
                ? v.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                : v;
    }

    /**
     * 3.6 Converta um horario local de Sao Paulo para o Instant (UTC) em formato ISO.
     * Ex.: 2026-12-06T18:00 em America/Sao_Paulo -> "2026-12-06T21:00:00Z"
     */
    public static String paraUtc(LocalDateTime horarioSaoPaulo) {
        return horarioSaoPaulo.atZone(ZoneId.of("America/Sao_Paulo")).toInstant().toString();
    }

    /**
     * 3.7 Formate a duracao entre dois instantes como "Xh Ymin". Ex.: 135 minutos -> "2h 15min"
     * Dica: Duration.between, toHours(), toMinutesPart() (Java 9)
     */
    public static String duracaoLegivel(Instant inicio, Instant fim) {
        Duration d = Duration.between(inicio, fim);
        return d.toHours() + "h " + d.toMinutesPart() + "min";
    }

    /** Usado no teste 3.x: formata data no padrao brasileiro. Ja resolvido. */
    public static String br(LocalDate data) {
        return data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    /** Dias entre duas datas (ja resolvido, para consulta). */
    public static long diasEntre(LocalDate a, LocalDate b) {
        return ChronoUnit.DAYS.between(a, b);
    }
}
