CREATE TABLE avaliacao (
            id              BIGSERIAL       PRIMARY KEY,
            nota            INT             NOT NULL,
            comentario      TEXT,
            data_criacao    TIMESTAMP          NOT NULL,
            filme_id        BIGINT          NOT NULL,
            CONSTRAINT      fk_avaliacao_filme
                FOREIGN KEY(filme_id) REFERENCES filme(id)
)