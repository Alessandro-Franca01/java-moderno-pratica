CREATE TABLE livro (
    id              BIGSERIAL PRIMARY KEY,
    titulo          VARCHAR(200) NOT NULL,
    autor           VARCHAR(120) NOT NULL,
    isbn            VARCHAR(17)  NOT NULL UNIQUE,
    ano_publicacao  INT          NOT NULL,
    disponivel      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE emprestimo (
    id               BIGSERIAL PRIMARY KEY,
    livro_id         BIGINT        NOT NULL REFERENCES livro (id),
    leitor           VARCHAR(120)  NOT NULL,
    data_emprestimo  DATE          NOT NULL,
    data_prevista    DATE          NOT NULL,
    data_devolucao   DATE,
    multa            NUMERIC(10, 2)
);

CREATE INDEX idx_emprestimo_abertos ON emprestimo (data_prevista) WHERE data_devolucao IS NULL;
