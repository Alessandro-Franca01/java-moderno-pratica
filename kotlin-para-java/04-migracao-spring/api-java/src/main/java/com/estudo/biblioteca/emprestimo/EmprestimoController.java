package com.estudo.biblioteca.emprestimo;

import com.estudo.biblioteca.emprestimo.EmprestimoDtos.EmprestimoRequest;
import com.estudo.biblioteca.emprestimo.EmprestimoDtos.EmprestimoResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class EmprestimoController {

    private final EmprestimoService service;

    @PostMapping("/livros/{livroId}/emprestimos")
    @ResponseStatus(HttpStatus.CREATED)
    public EmprestimoResponse emprestar(@PathVariable Long livroId, @Valid @RequestBody EmprestimoRequest req) {
        return service.emprestar(livroId, req.leitor());
    }

    @PostMapping("/emprestimos/{id}/devolucao")
    public EmprestimoResponse devolver(@PathVariable Long id) {
        return service.devolver(id);
    }

    @GetMapping("/emprestimos/atrasados")
    public List<EmprestimoResponse> atrasados() {
        return service.atrasados();
    }
}
