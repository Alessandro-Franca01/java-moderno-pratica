package com.estudo.biblioteca.emprestimo

import com.estudo.biblioteca.livro.Livro
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.math.BigDecimal
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/*
 * No Java, dataDevolucao e multa eram LocalDate/BigDecimal "que podem ser null" (só o comentário avisava).
 * Em Kotlin o tipo diz: LocalDate? e BigDecimal?. Quem usa é obrigado a tratar.
 * (protected set e não private set: entidades ficam "open" por causa do allOpen; veja Livro.kt)
 */
@Entity
class Emprestimo(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    val livro: Livro,
    val leitor: String,
    val dataEmprestimo: LocalDate,
    val dataPrevista: LocalDate,
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
) {
    var dataDevolucao: LocalDate? = null
        protected set
    var multa: BigDecimal? = null
        protected set

    /** Propriedade calculada (no Java: método isAberto()). */
    val aberto: Boolean get() = dataDevolucao == null

    fun diasDeAtraso(referencia: LocalDate): Long =
        ChronoUnit.DAYS.between(dataPrevista, referencia).coerceAtLeast(0)

    fun devolver(hoje: LocalDate, multaPorDia: BigDecimal) {
        check(aberto) { "empréstimo já devolvido" }
        dataDevolucao = hoje
        val atraso = diasDeAtraso(hoje)
        multa = if (atraso > 0) multaPorDia * atraso.toBigDecimal() else BigDecimal.ZERO
        livro.marcarDevolvido()
    }

    companion object {
        /** Fábrica nomeada no lugar do construtor que calculava a data prevista. */
        fun novo(livro: Livro, leitor: String, hoje: LocalDate, prazoDias: Int) =
            Emprestimo(livro, leitor, hoje, hoje.plusDays(prazoDias.toLong()))
    }
}

interface EmprestimoRepository : JpaRepository<Emprestimo, Long> {

    // Raw string: a JPQL fica legível em várias linhas, sem concatenação.
    @Query(
        """
        select e from Emprestimo e join fetch e.livro
        where e.dataDevolucao is null and e.dataPrevista < :hoje
        order by e.dataPrevista
        """,
    )
    fun atrasados(hoje: LocalDate): List<Emprestimo>
}
