package com.estudo.biblioteca.livro

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import org.springframework.data.jpa.repository.JpaRepository

/*
 * Entidade JPA em Kotlin: regras práticas
 *  - Use "class" comum, NÃO data class (equals/hashCode por todos os campos quebra Set e lazy loading).
 *  - Campos que o Hibernate altera: "var". O id é "Long?" (null até persistir).
 *  - plugin.jpa gera o construtor sem argumentos; allOpen (no build) abre a classe para proxies.
 *  - Lombok (@Getter/@Setter/@NoArgsConstructor) não é mais necessário.
 *  - "protected set" protege o estado: só os métodos de negócio mudam "disponivel".
 *    PEGADINHA: "private set" não compila aqui ("Private setters for open properties are prohibited"),
 *    porque o allOpen deixa a classe e as propriedades open. protected resolve.
 */
@Entity
class Livro(
    var titulo: String,
    var autor: String,
    val isbn: String,
    var anoPublicacao: Int,
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
) {
    var disponivel: Boolean = true
        protected set

    fun marcarEmprestado() {
        check(disponivel) { "livro já emprestado" }
        disponivel = false
    }

    fun marcarDevolvido() {
        disponivel = true
    }
}

/**
 * Mesmo repositório do Java. Bônus Kotlin: o Spring Data entende nulidade.
 * Um método que devolve "Livro?" devolve null em vez de Optional, e o
 * findByIdOrNull (extension do Spring Data) evita o Optional do findById.
 */
interface LivroRepository : JpaRepository<Livro, Long> {
    fun findByAutorContainingIgnoreCaseOrderByTitulo(autor: String): List<Livro>
    fun existsByIsbn(isbn: String): Boolean
    fun findByIsbn(isbn: String): Livro?
}
