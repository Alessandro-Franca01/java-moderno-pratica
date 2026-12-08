CREATE TABLE IF NOT EXISTS livro (
    id              BIGSERIAL PRIMARY KEY,
    titulo          VARCHAR(200) NOT NULL,
    autor           VARCHAR(120) NOT NULL,
    ano_publicacao  INT          NOT NULL,
    avaliacao       NUMERIC(2, 1)
);
