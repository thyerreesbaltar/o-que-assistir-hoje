package com.thyerre.estudo.o_que_assistir_hoje.exception;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;

import com.thyerre.estudo.o_que_assistir_hoje.dto.DetalheErroDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.ErrorDTO;

public class RecursoNaoEncontradosException extends RuntimeException {

    private final HttpStatus status;
    private final String erro;
    private final List<DetalheErroDTO> detalhe;
    private final LocalDateTime timeStamp;

    public RecursoNaoEncontradosException(List<DetalheErroDTO> detalhe, String erro, HttpStatus status){
        
        super("Filme(s) não foram encontrado(s)!");
        
        LocalDateTime dateTime = LocalDateTime.now();
        this.status = status;
        this.erro = erro;
        this.detalhe = detalhe;
        this.timeStamp = dateTime;
    }

    public ErrorDTO toError(){
        return  new ErrorDTO(status, erro, detalhe, timeStamp);
    }
}
