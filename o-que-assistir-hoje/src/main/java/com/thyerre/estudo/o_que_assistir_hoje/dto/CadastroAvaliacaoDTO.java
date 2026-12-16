package com.thyerre.estudo.o_que_assistir_hoje.dto;

import com.thyerre.estudo.o_que_assistir_hoje.model.Avaliacao;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CadastroAvaliacaoDTO(
    @Min(1) @Max(5) @NotNull Integer  nota,
    String comentario
) {
    public static CadastroAvaliacaoDTO from(Avaliacao avaliacao){
        return new CadastroAvaliacaoDTO(avaliacao.getNota(), avaliacao.getComentario());
    }
}
