package com.estudo.kotlin.fundamentos

import kotlin.properties.Delegates

/*
 * A06 - Scope functions e delegação
 * ==================================
 * Scope functions (let, run, with, apply, also) executam um bloco no contexto de um objeto.
 * A diferença é como o objeto aparece no bloco (this ou it) e o que o bloco devolve:
 *
 *   função | objeto no bloco | devolve            | uso típico
 *   let    | it              | resultado do bloco | x?.let { ... } (null check), transformar
 *   run    | this            | resultado do bloco | calcular algo usando membros do objeto
 *   with   | this            | resultado do bloco | with(obj) { a(); b() } (obj não é extension)
 *   apply  | this            | o próprio objeto   | configurar objeto (substitui builder/setters)
 *   also   | it              | o próprio objeto   | efeito colateral (log, validação) na cadeia
 *
 * Delegação:
 *   by lazy { }                      -> inicialização preguiçosa thread-safe (double-checked locking pronto)
 *   Delegates.observable             -> "listener" de mudança de propriedade
 *   class X(impl: I) : I by impl     -> padrão Decorator sem escrever os métodos repassados
 *   val x by map                     -> propriedades lidas de um Map
 */

// Uma classe "estilo Java", com setters, para mostrar o apply.
class RelatorioConfig {
    var titulo: String = ""
    var colunas: MutableList<String> = mutableListOf()
    var paisagem: Boolean = false
}

/**
 * JAVA:
 *   RelatorioConfig c = new RelatorioConfig();
 *   c.setTitulo("Vendas"); c.getColunas().add("produto"); c.setPaisagem(true);
 *   return c;
 */
fun configurarRelatorio(): RelatorioConfig = RelatorioConfig().apply {
    titulo = "Vendas"
    colunas += listOf("produto", "total")
    paisagem = true
}

/** also: efeito colateral sem quebrar a cadeia. */
fun normalizar(texto: String, log: MutableList<String>): String =
    texto.trim().lowercase()
        .also { log += "normalizado: $it" }

/** run: bloco com this e retorno calculado. */
fun resumo(config: RelatorioConfig): String = config.run {
    "$titulo (${colunas.size} colunas, ${if (paisagem) "paisagem" else "retrato"})"
}

/** with: mesma coisa que run, mas recebendo o objeto como argumento. */
fun montarCsv(linhas: List<List<String>>): String = with(StringBuilder()) {
    linhas.forEach { appendLine(it.joinToString(";")) }
    toString()
}

// ---------------------------------------------------------------------------
// by lazy: só calcula no primeiro acesso.
// JAVA: private volatile X x; X getX() { if (x == null) synchronized(...) { ... } }
// ---------------------------------------------------------------------------
class Catalogo {
    var carregamentos = 0
        private set

    val itens: List<String> by lazy {
        carregamentos++
        listOf("A", "B", "C") // imagine uma leitura cara de arquivo/banco
    }
}

// ---------------------------------------------------------------------------
// Delegates.observable: reage a cada alteração.
// ---------------------------------------------------------------------------
class Pedido {
    val historico = mutableListOf<String>()
    var status: String by Delegates.observable("NOVO") { _, antigo, novo ->
        historico += "$antigo -> $novo"
    }
}

// ---------------------------------------------------------------------------
// Delegação de classe: implementa a interface repassando tudo para "interno",
// e sobrescreve só o que interessa. Em Java você escreveria todos os métodos à mão.
// ---------------------------------------------------------------------------
class ListaComContagem<T>(private val interna: MutableList<T> = mutableListOf()) : MutableList<T> by interna {
    var adicoes = 0
        private set

    override fun add(element: T): Boolean {
        adicoes++
        return interna.add(element)
    }
}

// ---------------------------------------------------------------------------
// Propriedades lidas de um Map (útil com JSON/config dinâmica).
// ---------------------------------------------------------------------------
class Usuario(dados: Map<String, Any?>) {
    val nome: String by dados
    val idade: Int by dados
}

fun main() {
    println(resumo(configurarRelatorio()))
    val log = mutableListOf<String>()
    println(normalizar("  KoTLiN ", log) + " | log=$log")
    print(montarCsv(listOf(listOf("produto", "total"), listOf("Mouse", "240"))))

    val catalogo = Catalogo()
    println("carregamentos antes: ${catalogo.carregamentos}")
    catalogo.itens; catalogo.itens
    println("carregamentos depois de 2 acessos: ${catalogo.carregamentos}")

    val pedido = Pedido()
    pedido.status = "PAGO"; pedido.status = "ENVIADO"
    println(pedido.historico)

    val lista = ListaComContagem<String>()
    lista.add("a"); lista.add("b"); lista.remove("a")
    // toString/equals não fazem parte da interface, por isso usamos toList() para imprimir
    println("lista=${lista.toList()} adicoes=${lista.adicoes}")

    val u = Usuario(mapOf("nome" to "Ana", "idade" to 30))
    println("${u.nome} tem ${u.idade} anos")
}
