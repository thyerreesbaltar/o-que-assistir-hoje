package com.thyerre.estudo.o_que_assistir_hoje.dto;

import com.thyerre.estudo.o_que_assistir_hoje.model.Filme;
import com.thyerre.estudo.o_que_assistir_hoje.model.Genero;

public record FilmeDTO(
    String titulo,
    Integer anoLancamento,
    Genero genero,
    Integer duracaoMinutos,
    String sinopse,
    String poster
) {
    public static FilmeDTO from(Filme filme){
        return new FilmeDTO(
            filme.getTitulo(),
            filme.getAnoLancamento(),
            filme.getGenero(),
            filme.getDuracaoMinutos(),
            filme.getSinopse(), 
            filme.getPoster());
    }
}
