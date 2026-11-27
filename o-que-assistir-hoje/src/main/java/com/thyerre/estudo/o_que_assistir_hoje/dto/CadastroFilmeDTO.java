package com.thyerre.estudo.o_que_assistir_hoje.dto;

import com.thyerre.estudo.o_que_assistir_hoje.model.Genero;

public record CadastroFilmeDTO(
    String titulo,
    Integer anoLancamento,
    Genero genero,
    Integer duracaoMinutos,
    String poster
) {

}
