package com.estudo.biblioteca.livro

import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder

/*
 * Mesmas anotações do Java. Diferenças:
 *  - @RequestParam autor: String? -> o Spring entende que é opcional pela nulidade (sem required = false)
 *  - funções de corpo-expressão (=) para endpoints de uma linha
 */
@RestController
@RequestMapping("/livros")
class LivroController(private val service: LivroService) {

    @GetMapping
    fun listar(@RequestParam autor: String?): List<LivroResponse> = service.listar(autor)

    @GetMapping("/{id}")
    fun buscar(@PathVariable id: Long) = service.buscar(id)

    @PostMapping
    fun criar(@Valid @RequestBody req: LivroRequest): ResponseEntity<LivroResponse> {
        val criado = service.criar(req)
        val location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criado.id).toUri()
        return ResponseEntity.created(location).body(criado)
    }

    @PutMapping("/{id}")
    fun atualizar(@PathVariable id: Long, @Valid @RequestBody req: LivroRequest) = service.atualizar(id, req)

    @DeleteMapping("/{id}")
    fun remover(@PathVariable id: Long): ResponseEntity<Unit> {
        service.remover(id)
        return ResponseEntity.noContent().build()
    }
}
