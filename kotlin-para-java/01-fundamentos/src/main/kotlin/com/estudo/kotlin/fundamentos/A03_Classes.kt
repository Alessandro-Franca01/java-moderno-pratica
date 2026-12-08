package com.estudo.kotlin.fundamentos

import java.math.BigDecimal

/*
 * A03 - Classes: adeus boilerplate (e adeus Lombok)
 * ==================================================
 * Mapa Java -> Kotlin
 *   class + campos + construtor + getters/setters -> class Pessoa(val nome: String, var idade: Int)
 *   record / @Data / @Value (Lombok)              -> data class
 *   @Builder / sobrecarga de construtores         -> parâmetros com valor padrão + argumentos nomeados
 *   withX() em record                             -> copy(x = ...)
 *   static / classe utilitária                    -> companion object ou função top-level
 *   Singleton (enum ou holder)                    -> object
 *   sealed interface + records (Java 17)          -> sealed interface + data class/object
 *   classes são abertas por padrão (final opcional) -> classes são FINAL por padrão (open opcional)
 *   package-private                               -> internal (visível no módulo)
 */

// ---------------------------------------------------------------------------
// 1) Classe comum com construtor primário.
// JAVA (~25 linhas): campos privados, construtor, getNome(), getIdade(), setIdade(), validação.
// ---------------------------------------------------------------------------
class Conta(val titular: String, saldoInicial: BigDecimal = BigDecimal.ZERO) {

    // Propriedade com setter privado: lê de fora, altera só por dentro.
    var saldo: BigDecimal = saldoInicial
        private set

    // init roda junto com o construtor primário (como o corpo do construtor em Java).
    init {
        require(titular.isNotBlank()) { "titular obrigatório" }
    }

    // Propriedade calculada: em Java seria um método isNegativa().
    val negativa: Boolean get() = saldo < BigDecimal.ZERO

    fun depositar(valor: BigDecimal) {
        require(valor > BigDecimal.ZERO) { "depósito deve ser positivo" }
        saldo += valor // operador + em BigDecimal: Kotlin traduz para saldo.add(valor)
    }

    override fun toString() = "Conta($titular, saldo=$saldo)"
}

// ---------------------------------------------------------------------------
// 2) data class = record do Java + copy + destructuring.
// JAVA: public record Produto(String nome, BigDecimal preco, String categoria) {}
// ---------------------------------------------------------------------------
data class Produto(
    val nome: String,
    val preco: BigDecimal,
    val categoria: String = "geral",   // valor padrão: substitui sobrecarga/builder
    val tags: List<String> = emptyList(),
)

// ---------------------------------------------------------------------------
// 3) object: singleton thread-safe sem código nenhum.
// JAVA: public enum Configuracao { INSTANCIA; ... } ou o padrão holder.
// ---------------------------------------------------------------------------
object Contador {
    private var valor = 0
    fun proximo(): Int = ++valor
    fun zerar() { valor = 0 }
}

// ---------------------------------------------------------------------------
// 4) companion object: o lugar dos "statics" e das fábricas.
// JAVA: public static Email of(String s) { ... }   + construtor privado
// ---------------------------------------------------------------------------
class Email private constructor(val valor: String) {
    companion object {
        private val REGEX = Regex("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")

        fun of(texto: String): Email? =
            texto.trim().lowercase().takeIf { REGEX.matches(it) }?.let(::Email)
    }

    override fun toString() = valor
}

// ---------------------------------------------------------------------------
// 5) value class: um "tipo próprio" sem custo de objeto em runtime (vira o tipo interno).
// Evita trocar CPF por e-mail em parâmetros String, String.
// ---------------------------------------------------------------------------
@JvmInline
value class Cpf(val numero: String) {
    init {
        require(numero.length == 11 && numero.all(Char::isDigit)) { "CPF deve ter 11 dígitos" }
    }

    fun formatado() = "${numero.take(3)}.${numero.substring(3, 6)}.${numero.substring(6, 9)}-${numero.takeLast(2)}"
}

// ---------------------------------------------------------------------------
// 6) sealed: hierarquia fechada. O when fica exaustivo SEM else, e se alguém
// adicionar um subtipo novo, todo when que não trata vira erro de compilação.
// JAVA 21:
//   sealed interface Pagamento permits Pix, Cartao, Boleto {}
//   record Pix(String chave) implements Pagamento {}
//   switch (p) { case Pix x -> ...; case Cartao c when c.parcelas() > 1 -> ...; }
// ---------------------------------------------------------------------------
sealed interface Pagamento {
    data class Pix(val chave: String) : Pagamento
    data class Cartao(val numero: String, val parcelas: Int) : Pagamento
    data object Boleto : Pagamento // data object: toString bonito, sem estado
}

fun taxa(pagamento: Pagamento, valor: BigDecimal): BigDecimal = when (pagamento) {
    is Pagamento.Pix -> BigDecimal.ZERO
    // guard condition (Kotlin 2.2+): o "when" do Java 21 também tem
    is Pagamento.Cartao if pagamento.parcelas > 1 -> valor * BigDecimal("0.05")
    is Pagamento.Cartao -> valor * BigDecimal("0.02")
    Pagamento.Boleto -> BigDecimal("3.50")
}

// ---------------------------------------------------------------------------
// 7) enum com propriedades e métodos: igual ao Java, só que mais curto.
// ---------------------------------------------------------------------------
enum class Status(val descricao: String) {
    ABERTO("Em aberto"), PAGO("Pago"), CANCELADO("Cancelado");

    fun finalizado() = this != ABERTO
}

// ---------------------------------------------------------------------------
// 8) Herança: tudo é final por padrão. Para herdar, marque "open" (e o método também).
// É por isso que o Spring precisa do plugin kotlin-spring (módulo 04): ele abre
// as classes anotadas para o proxy CGLIB funcionar.
// ---------------------------------------------------------------------------
open class Animal(val nome: String) {
    open fun som() = "..."
    fun apresentar() = "$nome faz ${som()}"
}

class Cachorro(nome: String) : Animal(nome) {
    override fun som() = "au au"
}

fun main() {
    val conta = Conta("Ana", BigDecimal("100"))
    conta.depositar(BigDecimal("50"))
    println(conta)
    // conta.saldo = BigDecimal.TEN  // não compila: setter privado

    val p1 = Produto("Teclado", BigDecimal("199.90"))
    val p2 = p1.copy(preco = BigDecimal("149.90"), tags = listOf("promo"))
    println(p1)
    println(p2)
    println("p1 == p1.copy()? ${p1 == p1.copy()}") // equals estrutural
    val (nome, preco) = p2 // destructuring por posição (component1, component2)
    println("nome=$nome preco=$preco")

    // argumentos nomeados: dá para pular os opcionais e trocar a ordem
    val p3 = Produto(preco = BigDecimal.ONE, nome = "Caneta", categoria = "papelaria")
    println(p3)

    println("Contador: ${Contador.proximo()}, ${Contador.proximo()}")
    println("Email válido: ${Email.of(" Ana@Exemplo.com ")}, inválido: ${Email.of("ana@")}")
    println("CPF: ${Cpf("12345678901").formatado()}")

    val pagamentos = listOf(Pagamento.Pix("chave"), Pagamento.Cartao("4111", 3), Pagamento.Boleto)
    pagamentos.forEach { println("$it -> taxa ${taxa(it, BigDecimal("100"))}") }

    println(Status.PAGO.descricao + " finalizado? " + Status.PAGO.finalizado())
    println(Cachorro("Rex").apresentar())
}
