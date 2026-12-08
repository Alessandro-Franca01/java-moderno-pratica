package com.estudo.biblioteca.livro

import com.estudo.biblioteca.erro.RecursoNaoEncontradoException
import com.estudo.biblioteca.erro.RegraDeNegocioException
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/*
 * JAVA: @Slf4j + @RequiredArgsConstructor + private final LivroRepository repository;
 * KOTLIN: injeção pelo construtor primário (sem @Autowired, sem Lombok) e logger manual.
 */
@Service
@Transactional(readOnly = true)
class LivroService(private val repository: LivroRepository) {

    private val log = LoggerFactory.getLogger(javaClass)

    /** autor: String? deixa explícito que o filtro é opcional (no Java era um String que podia ser null). */
    fun listar(autor: String?): List<LivroResponse> {
        val livros = if (autor.isNullOrBlank()) {
            repository.findAll(Sort.by("titulo"))
        } else {
            repository.findByAutorContainingIgnoreCaseOrderByTitulo(autor) // smart cast: aqui autor é String
        }
        return livros.map { it.paraResponse() } // nada de stream().map().toList()
    }

    fun buscar(id: Long): LivroResponse = buscarEntidade(id).paraResponse()

    @Transactional
    fun criar(req: LivroRequest): LivroResponse {
        if (repository.existsByIsbn(req.isbn)) throw RegraDeNegocioException("Já existe livro com ISBN ${req.isbn}")
        val salvo = repository.save(Livro(req.titulo, req.autor, req.isbn, req.anoPublicacao))
        log.info("Livro criado: {}", salvo.id)
        return salvo.paraResponse()
    }

    /** apply no lugar de três setters; o dirty checking do Hibernate faz o UPDATE. */
    @Transactional
    fun atualizar(id: Long, req: LivroRequest): LivroResponse =
        buscarEntidade(id).apply {
            titulo = req.titulo
            autor = req.autor
            anoPublicacao = req.anoPublicacao
        }.paraResponse()

    @Transactional
    fun remover(id: Long) {
        if (!repository.existsById(id)) throw RecursoNaoEncontradoException("Livro $id não encontrado")
        repository.deleteById(id)
    }

    /** JAVA: findById(id).orElseThrow(() -> new X(...)). KOTLIN: findByIdOrNull + elvis com throw. */
    private fun buscarEntidade(id: Long): Livro =
        repository.findByIdOrNull(id) ?: throw RecursoNaoEncontradoException("Livro $id não encontrado")
}
