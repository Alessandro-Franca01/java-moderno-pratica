package com.estudo.reativo

import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import kotlinx.coroutines.flow.Flow
import org.springframework.data.annotation.Id
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.relational.core.mapping.Table
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.math.BigDecimal

/*
 * Spring Data R2DBC: sem JPA, sem lazy loading, sem proxy. Por isso a entidade pode ser
 * uma data class imutável (diferente do módulo 04). id null = registro novo (INSERT).
 */
@Table("livro")
data class Livro(
    @Id val id: Long? = null,
    val titulo: String,
    val autor: String,
    val anoPublicacao: Int,
    val avaliacao: BigDecimal? = null,
)

data class LivroRequest(
    @NotBlank val titulo: String,
    @NotBlank val autor: String,
    @Min(1450) val anoPublicacao: Int,
    @DecimalMin("0.0") @DecimalMax("5.0") val avaliacao: BigDecimal? = null,
)

fun LivroRequest.paraEntidade(id: Long? = null) = Livro(id, titulo, autor, anoPublicacao, avaliacao)

/*
 * JAVA (Reactor):
 *   interface LivroRepository extends ReactiveCrudRepository<Livro, Long> {
 *       Flux<Livro> findByAutorContainingIgnoreCase(String autor);
 *       Mono<Long> countByAvaliacaoIsNull();
 *   }
 * KOTLIN (coroutines): Mono<T> -> suspend fun (T ou T?), Flux<T> -> Flow<T>.
 */
interface LivroRepository : CoroutineCrudRepository<Livro, Long> {
    fun findByAutorContainingIgnoreCase(autor: String): Flow<Livro>
    suspend fun countByAvaliacaoIsNull(): Long

    @Query("SELECT AVG(avaliacao) FROM livro WHERE avaliacao IS NOT NULL")
    suspend fun mediaAvaliacoes(): BigDecimal?
}
