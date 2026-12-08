package com.estudo.reativo

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode

class LivroNaoEncontradoException(id: Long) : RuntimeException("Livro $id não encontrado")

data class Estatisticas(val total: Long, val semAvaliacao: Long, val media: BigDecimal?, val autores: Int)

@Service
class LivroService(private val repository: LivroRepository) {

    // Eventos de "livro novo" para quem estiver ouvindo o SSE (/livros/novidades).
    private val _novidades = MutableSharedFlow<Livro>(extraBufferCapacity = 64)
    val novidades: SharedFlow<Livro> = _novidades.asSharedFlow()

    /** Flow no retorno: o WebFlux faz streaming (JSON array) sem montar a lista toda em memória. */
    fun listar(autor: String?): Flow<Livro> =
        if (autor.isNullOrBlank()) repository.findAll() else repository.findByAutorContainingIgnoreCase(autor)

    /**
     * JAVA (Reactor):
     *   return repository.findById(id).switchIfEmpty(Mono.error(new LivroNaoEncontradoException(id)));
     * KOTLIN: suspend + elvis. Lê como código síncrono, mas não bloqueia nenhuma thread.
     */
    suspend fun buscar(id: Long): Livro = repository.findById(id) ?: throw LivroNaoEncontradoException(id)

    suspend fun criar(req: LivroRequest): Livro =
        repository.save(req.paraEntidade()).also { _novidades.emit(it) }

    suspend fun atualizar(id: Long, req: LivroRequest): Livro {
        buscar(id) // garante 404 se não existir
        return repository.save(req.paraEntidade(id))
    }

    suspend fun remover(id: Long) {
        if (!repository.existsById(id)) throw LivroNaoEncontradoException(id)
        repository.deleteById(id)
    }

    /**
     * Três consultas em PARALELO e combinação do resultado.
     * JAVA (Reactor):
     *   Mono.zip(repo.count(), repo.countByAvaliacaoIsNull(), repo.mediaAvaliacoes().defaultIfEmpty(...), autores)
     *       .map(t -> new Estatisticas(t.getT1(), t.getT2(), ...));
     * KOTLIN: coroutineScope + async, com nomes de variáveis em vez de getT1(), getT2()...
     */
    suspend fun estatisticas(): Estatisticas = coroutineScope {
        val total = async { repository.count() }
        val semAvaliacao = async { repository.countByAvaliacaoIsNull() }
        val media = async { repository.mediaAvaliacoes()?.setScale(2, RoundingMode.HALF_UP) }
        val autores = async { repository.findAll().toList().map { it.autor }.distinct().size }
        Estatisticas(total.await(), semAvaliacao.await(), media.await(), autores.await())
    }
}
