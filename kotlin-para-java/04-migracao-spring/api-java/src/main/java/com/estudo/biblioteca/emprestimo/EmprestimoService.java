package com.estudo.biblioteca.emprestimo;

import com.estudo.biblioteca.BibliotecaProperties;
import com.estudo.biblioteca.emprestimo.EmprestimoDtos.EmprestimoResponse;
import com.estudo.biblioteca.erro.RecursoNaoEncontradoException;
import com.estudo.biblioteca.erro.RegraDeNegocioException;
import com.estudo.biblioteca.livro.Livro;
import com.estudo.biblioteca.livro.LivroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmprestimoService {

    private final EmprestimoRepository emprestimos;
    private final LivroRepository livros;
    private final BibliotecaProperties props;
    private final Clock clock;

    public EmprestimoResponse emprestar(Long livroId, String leitor) {
        Livro livro = livros.findById(livroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro " + livroId + " não encontrado"));
        if (!livro.isDisponivel()) {
            throw new RegraDeNegocioException("Livro '" + livro.getTitulo() + "' já está emprestado");
        }
        livro.marcarEmprestado();
        Emprestimo e = emprestimos.save(new Emprestimo(livro, leitor, hoje(), props.prazoDias()));
        return EmprestimoResponse.de(e, hoje());
    }

    public EmprestimoResponse devolver(Long emprestimoId) {
        Emprestimo e = emprestimos.findById(emprestimoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo " + emprestimoId + " não encontrado"));
        if (!e.isAberto()) {
            throw new RegraDeNegocioException("Empréstimo " + emprestimoId + " já foi devolvido");
        }
        e.devolver(hoje(), props.multaPorDia());
        return EmprestimoResponse.de(e, hoje());
    }

    @Transactional(readOnly = true)
    public List<EmprestimoResponse> atrasados() {
        LocalDate hoje = hoje();
        return emprestimos.atrasados(hoje).stream().map(e -> EmprestimoResponse.de(e, hoje)).toList();
    }

    private LocalDate hoje() {
        return LocalDate.now(clock);
    }
}
