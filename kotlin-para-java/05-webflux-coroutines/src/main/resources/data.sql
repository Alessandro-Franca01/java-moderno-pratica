INSERT INTO livro (titulo, autor, ano_publicacao, avaliacao)
SELECT * FROM (VALUES
    ('Effective Java', 'Joshua Bloch', 2018, 4.8),
    ('Kotlin in Action', 'Dmitry Jemerov', 2017, 4.6),
    ('Kotlin Coroutines: Deep Dive', 'Marcin Moskała', 2022, 4.7),
    ('Clean Code', 'Robert C. Martin', 2008, 4.2),
    ('Reactive Spring', 'Josh Long', 2020, NULL)
) AS v(titulo, autor, ano_publicacao, avaliacao)
WHERE NOT EXISTS (SELECT 1 FROM livro);
