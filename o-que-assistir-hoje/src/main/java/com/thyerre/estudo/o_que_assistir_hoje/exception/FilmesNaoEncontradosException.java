package com.thyerre.estudo.o_que_assistir_hoje.exception;

public class FilmesNaoEncontradosException extends RuntimeException {

    public FilmesNaoEncontradosException(){
        super("Filme(s) não foram encontrado(s)!");
    }
}
