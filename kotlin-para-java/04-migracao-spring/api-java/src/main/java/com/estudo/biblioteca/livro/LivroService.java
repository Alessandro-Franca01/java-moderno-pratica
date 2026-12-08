package com.estudo.biblioteca.livro;

import com.estudo.biblioteca.erro.RecursoNaoEncontradoException;
import com.estudo.biblioteca.erro.RegraDeNegocioException;
import com.estudo.biblioteca.livro.LivroDtos.LivroRequest;
import com.estudo.biblioteca.livro.LivroDtos.LivroResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LivroService {

    private final LivroRepository repository;

    public List<LivroResponse> listar(String autor) {
        List<Livro> livros = (autor == null || autor.isBlank())
                ? repository.findAll(org.springframework.data.domain.Sort.by("titulo"))
                : repository.findByAutorContainingIgnoreCaseOrderByTitulo(autor);
        return livros.stream().map(LivroResponse::de).toList();
    }

    public LivroResponse buscar(Long id) {
        return repository.findById(id)
                .map(LivroResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro " + id + " não encontrado"));
    }

    @Transactional
    public LivroResponse criar(LivroRequest req) {
        if (repository.existsByIsbn(req.isbn())) {
            throw new RegraDeNegocioException("Já existe livro com ISBN " + req.isbn());
        }
        Livro salvo = repository.save(new Livro(req.titulo(), req.autor(), req.isbn(), req.anoPublicacao()));
        log.info("Livro criado: {}", salvo.getId());
        return LivroResponse.de(salvo);
    }

    @Transactional
    public LivroResponse atualizar(Long id, LivroRequest req) {
        Livro livro = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro " + id + " não encontrado"));
        livro.setTitulo(req.titulo());
        livro.setAutor(req.autor());
        livro.setAnoPublicacao(req.anoPublicacao());
        return LivroResponse.de(livro); // dirty checking: o Hibernate faz o UPDATE no commit
    }

    @Transactional
    public void remover(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Livro " + id + " não encontrado");
        }
        repository.deleteById(id);
    }
}
