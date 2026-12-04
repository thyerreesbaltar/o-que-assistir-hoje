package com.thyerre.estudo.o_que_assistir_hoje.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL) // Ignora qualquer atributo que seja null e não o apresenta no JSON
public record DetalheErroDTO(
    String campo,
    String mensagem
) {

}
