package com.estudo.biblioteca.emprestimo

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class EmprestimoController(private val service: EmprestimoService) {

    @PostMapping("/livros/{livroId}/emprestimos")
    @ResponseStatus(HttpStatus.CREATED)
    fun emprestar(@PathVariable livroId: Long, @Valid @RequestBody req: EmprestimoRequest) =
        service.emprestar(livroId, req.leitor)

    @PostMapping("/emprestimos/{id}/devolucao")
    fun devolver(@PathVariable id: Long) = service.devolver(id)

    @GetMapping("/emprestimos/atrasados")
    fun atrasados() = service.atrasados()
}
