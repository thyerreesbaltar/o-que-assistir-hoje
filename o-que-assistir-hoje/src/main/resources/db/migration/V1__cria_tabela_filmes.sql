CREATE TABLE filme (
        id              BIGSERIAL       PRIMARY KEY,
        titulo          VARCHAR(100)    NOT NULL,
        anoLancamento   INT             NOT NULL,
        duracaoMinutos  INT             NOT NULL,
        sinopse         TEXT            NOT NULL,
        poster          VARCHAR(500)    NOT NULL,
        genero          VARCHAR(20)     NOT NULL DEFAULT 'ACAO'
       CHECK (genero IN ( 
            'ACAO',
            'COMEDIA',
            'DRAMA',
            'TERROR',
            'FICCAO_CIENTIFICA',
            'ROMANCE',
            'ANIMACAO'
        ))
);