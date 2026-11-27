package com.thyerre.estudo.o_que_assistir_hoje.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.thyerre.estudo.o_que_assistir_hoje.exception.FilmesNaoEncontradosException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FilmesNaoEncontradosException.class)
    public ProblemDetail handlerFilmesNaoEncotrado(FilmesNaoEncontradosException ex){
        return  ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(NullPointerException.class)
    public ProblemDetail handlerFilmesNaoEncotrado(NullPointerException ex){
        return  ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Filme(s) não foram encontrado(s)!");
    }

    //Foi utilizado o IllegalArgumentException em vez de ser criada uma classe 
    //pois java.lang.IllegalArgumentException é a classe pai (superclasse) e a classe personalizada é a classe filha (subclasse)
    //Quando o Enum.valueOf() falha dentro da biblioteca padrão do Java, o próprio JDK executa throw new IllegalArgumentException("No enum constant ..."). 
    //Ele instancia diretamente a classe pai (IllegalArgumentException),
    //não a classe filha (SuaExcecao).
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handlerGeneroIllegal(IllegalArgumentException ex){
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "O parâmetro do genêro informado não existe.");
    }


    // 3. Fallback genérico para qualquer outra exceção não tratada acima
    @ExceptionHandler(Exception.class)
    public ProblemDetail handlerErro500(Exception ex) {

        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno no servidor");
    }
}
