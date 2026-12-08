package com.estudo.biblioteca.emprestimo

import com.estudo.biblioteca.BibliotecaProperties
import com.estudo.biblioteca.erro.RecursoNaoEncontradoException
import com.estudo.biblioteca.erro.RegraDeNegocioException
import com.estudo.biblioteca.livro.LivroRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.LocalDate

@Service
@Transactional
class EmprestimoService(
    private val emprestimos: EmprestimoRepository,
    private val livros: LivroRepository,
    private val props: BibliotecaProperties,
    private val clock: Clock,
) {
    /** Propriedade calculada no lugar do método privado hoje(). */
    private val hoje: LocalDate get() = LocalDate.now(clock)

    fun emprestar(livroId: Long, leitor: String): EmprestimoResponse {
        val livro = livros.findByIdOrNull(livroId) ?: throw RecursoNaoEncontradoException("Livro $livroId não encontrado")
        if (!livro.disponivel) throw RegraDeNegocioException("Livro '${livro.titulo}' já está emprestado")
        livro.marcarEmprestado()
        return emprestimos.save(Emprestimo.novo(livro, leitor, hoje, props.prazoDias)).paraResponse(hoje)
    }

    fun devolver(emprestimoId: Long): EmprestimoResponse {
        val e = emprestimos.findByIdOrNull(emprestimoId)
            ?: throw RecursoNaoEncontradoException("Empréstimo $emprestimoId não encontrado")
        if (!e.aberto) throw RegraDeNegocioException("Empréstimo $emprestimoId já foi devolvido")
        e.devolver(hoje, props.multaPorDia)
        return e.paraResponse(hoje)
    }

    @Transactional(readOnly = true)
    fun atrasados(): List<EmprestimoResponse> {
        val hoje = hoje // lê o relógio uma vez só
        return emprestimos.atrasados(hoje).map { it.paraResponse(hoje) }
    }
}
