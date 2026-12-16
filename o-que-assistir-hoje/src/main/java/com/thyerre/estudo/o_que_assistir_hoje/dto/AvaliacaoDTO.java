package com.thyerre.estudo.o_que_assistir_hoje.dto;

import java.time.LocalDateTime;

import com.thyerre.estudo.o_que_assistir_hoje.model.Avaliacao;

public record AvaliacaoDTO(
    Integer  nota,
    String comentario,
    LocalDateTime dateTime
) {
    public static AvaliacaoDTO from(Avaliacao avaliacao){
        return new AvaliacaoDTO(avaliacao.getNota(), avaliacao.getComentario(), avaliacao.getDataCriacao());
    }
}