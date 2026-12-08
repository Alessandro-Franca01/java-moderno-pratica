package com.estudo.kotlin.interop.legado;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * POJO Java "clássico" que continua existindo durante a migração.
 * @NullMarked: tudo aqui é não nulo, EXCETO o que tem @Nullable.
 * O Kotlin enxerga: nome: String, email: String, apelido: String?
 */
@NullMarked
public class ClienteLegado {
    private final long id;
    private String nome;
    private String email;
    private @Nullable String apelido;
    private boolean ativo = true;

    public ClienteLegado(long id, String nome, String email, @Nullable String apelido) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.apelido = apelido;
    }

    public long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public @Nullable String getApelido() { return apelido; }
    public void setApelido(@Nullable String apelido) { this.apelido = apelido; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
