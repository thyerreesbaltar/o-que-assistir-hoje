package com.thyerre.estudo.o_que_assistir_hoje.dto;

import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL) // Ignora qualquer atributo que seja null e não o apresenta no JSON
public record DetalheErroDTO(
    String campo,
    String mensagem
) {
    public static List<DetalheErroDTO> obterListaDetalhes(String campo, String mensagem) {
        return Arrays.asList(new DetalheErroDTO(campo, mensagem));
    }
}
