package com.estudo.kotlin.fundamentos

/*
 * A01 - O básico: o que muda quando você sai do Java
 * ===================================================
 * Rode o main() deste arquivo pela IDE (ícone verde ao lado do "fun main").
 *
 * Mapa mental Java -> Kotlin
 *   final var x = 1;            -> val x = 1          (imutável, tipo inferido)
 *   int y = 1;                  -> var y = 1          (mutável)
 *   String.format("%s", a)     -> "$a" / "${a.b}"     (string template)
 *   """ text block """          -> """ raw string """.trimIndent()
 *   switch (x) { case ... }     -> when (x) { ... }    (é expressão, devolve valor)
 *   a.equals(b)                 -> a == b              (== chama equals e trata null)
 *   a == b (referência)         -> a === b
 *   void                        -> Unit
 *   Object                      -> Any
 *   checked exceptions          -> não existem (nada de throws obrigatório)
 *   try-with-resources          -> .use { }
 *   static utilitário           -> função de nível superior (top-level), sem classe
 */

// JAVA: public static final int LIMITE = 3;   (dentro de alguma classe Constantes)
const val LIMITE = 3 // constante de compilação, no nível do arquivo

// JAVA: public static String saudacao(String nome) { return "Olá, " + nome + "!"; }
// Função de corpo-expressão: o "=" substitui { return ... }.
fun saudacao(nome: String): String = "Olá, $nome! Seu nome tem ${nome.length} letras."

/** if é expressão em Kotlin: não existe operador ternário (cond ? a : b) porque não é preciso. */
fun maior(a: Int, b: Int) = if (a > b) a else b

/**
 * when substitui o switch e é muito mais poderoso: aceita faixas, tipos, condições arbitrárias
 * e, usado como expressão, o compilador exige que todos os casos sejam cobertos (else).
 *
 * JAVA 21:
 *   return switch (nota) {
 *       case 10 -> "perfeito";
 *       case 7, 8, 9 -> "aprovado";
 *       default -> nota >= 0 && nota < 7 ? "reprovado" : "inválida";
 *   };
 */
fun conceito(nota: Int): String = when (nota) {
    10 -> "perfeito"
    in 7..9 -> "aprovado"      // faixa fechada 7 até 9
    in 0..<7 -> "reprovado"    // ..< = faixa aberta no fim (0 até 6)
    else -> "inválida"
}

/** when sem argumento = cadeia de if/else if mais legível. */
fun classificarTemperatura(celsius: Double) = when {
    celsius < 0 -> "congelando"
    celsius < 20 -> "frio"
    celsius < 30 -> "agradável"
    else -> "quente"
}

/**
 * try também é expressão. E não há checked exception: toIntOrNull nem precisaria de try,
 * mas aqui o objetivo é mostrar a sintaxe.
 * JAVA: int n; try { n = Integer.parseInt(s); } catch (NumberFormatException e) { n = -1; }
 */
fun paraInteiro(texto: String): Int = try {
    texto.trim().toInt()
} catch (e: NumberFormatException) {
    -1
}

/**
 * require/check/error: validações idiomáticas.
 * require -> IllegalArgumentException (argumento ruim), check -> IllegalStateException (estado ruim).
 * JAVA: if (valor <= 0) throw new IllegalArgumentException("...");
 */
fun sacar(saldo: Double, valor: Double): Double {
    require(valor > 0) { "valor deve ser positivo, recebi $valor" }
    check(saldo >= valor) { "saldo insuficiente" }
    return saldo - valor
}

/**
 * Laços: for sempre itera sobre algo (não existe for(;;) clássico).
 * JAVA: for (int i = 0; i < 10; i += 2) ...
 */
fun pares(ate: Int): List<Int> {
    val resultado = mutableListOf<Int>()
    for (i in 0..ate step 2) resultado += i  // += em lista mutável chama add
    return resultado
}

fun contagemRegressiva(de: Int): String = (de downTo 1).joinToString(", ")

/** Raw string: equivale ao text block do Java 15+. trimIndent remove a indentação comum. */
fun cartao(nome: String, curso: String) = """
    |Aluno: $nome
    |Curso: $curso
    """.trimMargin()

/**
 * Igualdade: == em Kotlin chama equals() (e é null-safe). === compara referência.
 * O erro clássico do Java (comparar String com ==) simplesmente não acontece.
 */
fun igualdades(): Pair<Boolean, Boolean> {
    val a = String(charArrayOf('o', 'i'))
    val b = String(charArrayOf('o', 'i'))
    return (a == b) to (a === b) // (true, false)
}

/**
 * Nothing: tipo de quem "nunca retorna" (sempre lança). Por isso falhar() pode ser usado
 * em qualquer lugar que espera um valor, por exemplo do lado direito de um ?: (elvis).
 */
fun falhar(mensagem: String): Nothing = throw IllegalStateException(mensagem)

fun main() {
    println(saudacao("Alessandro"))
    println("maior(3, 7) = ${maior(3, 7)}")
    println("conceito(8) = ${conceito(8)}, conceito(5) = ${conceito(5)}")
    println("classificarTemperatura(25.0) = ${classificarTemperatura(25.0)}")
    println("paraInteiro(\" 42 \") = ${paraInteiro(" 42 ")}, paraInteiro(\"x\") = ${paraInteiro("x")}")
    println("pares(10) = ${pares(10)}")
    println("contagemRegressiva(5) = ${contagemRegressiva(5)}")
    println(cartao("Ana", "Kotlin"))
    println("igualdades() = ${igualdades()}")
    println("sacar(100.0, 30.0) = ${sacar(100.0, 30.0)}")
    runCatching { sacar(10.0, 30.0) }.onFailure { println("sacar(10, 30) falhou: ${it.message}") }
}
