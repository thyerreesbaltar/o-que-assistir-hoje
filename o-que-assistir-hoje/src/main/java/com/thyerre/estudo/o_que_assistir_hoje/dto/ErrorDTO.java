package com.thyerre.estudo.o_que_assistir_hoje.dto;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;

public record ErrorDTO(
    HttpStatus status,
    String erro,
    List<DetalheErroDTO> detalhes,
    LocalDateTime timeStamp 
) {
    public static ErrorDTO from(HttpStatus status, String erro, List<DetalheErroDTO> detalhes){
        LocalDateTime dateTime = LocalDateTime.now();
        return new ErrorDTO(status, erro, detalhes, dateTime);
    }
    public ErrorDTO setDetalhe(DetalheErroDTO detalhe){
        return new ErrorDTO(this.status, this.erro, Arrays.asList(detalhe), this.timeStamp);
    }
}
