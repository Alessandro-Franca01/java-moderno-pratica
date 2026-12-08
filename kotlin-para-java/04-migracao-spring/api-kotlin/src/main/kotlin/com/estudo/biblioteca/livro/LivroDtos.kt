package com.estudo.biblioteca.livro

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

/*
 * JAVA: records dentro de uma classe "holder" LivroDtos.
 * KOTLIN: data classes soltas no arquivo. As anotações de validação vão direto no parâmetro
 * graças ao -Xannotation-default-target=param-property (ver build.gradle.kts).
 * Antes do Kotlin 2.2 era preciso escrever @field:NotBlank.
 */
data class LivroRequest(
    @NotBlank val titulo: String,
    @NotBlank val autor: String,
    @NotBlank @Pattern(regexp = "^[0-9-]{10,17}$", message = "ISBN inválido") val isbn: String,
    @Min(1450) @Max(2100) val anoPublicacao: Int,
)

data class LivroResponse(
    val id: Long,
    val titulo: String,
    val autor: String,
    val isbn: String,
    val anoPublicacao: Int,
    val disponivel: Boolean,
)

/**
 * JAVA: public static LivroResponse de(Livro l) { ... } dentro do record.
 * KOTLIN: extension function de mapeamento, fora das duas classes (nem a entidade nem o DTO
 * precisam conhecer um ao outro). "id!!" porque uma entidade persistida sempre tem id.
 */
fun Livro.paraResponse() = LivroResponse(id!!, titulo, autor, isbn, anoPublicacao, disponivel)
