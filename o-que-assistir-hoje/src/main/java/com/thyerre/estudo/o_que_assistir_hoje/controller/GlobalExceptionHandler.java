package com.thyerre.estudo.o_que_assistir_hoje.controller;

import java.time.Year;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.thyerre.estudo.o_que_assistir_hoje.dto.DetalheErroDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.ErrorDTO;
import com.thyerre.estudo.o_que_assistir_hoje.exception.RecursoNaoEncontradosException;

import tools.jackson.databind.exc.InvalidFormatException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradosException.class)
    public ResponseEntity<ErrorDTO> handlerFilmesNaoEncotrado(RecursoNaoEncontradosException ex) {

        ErrorDTO er = ex.toError();
        return ResponseEntity.status(er.status()).body(er);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDTO> handlerValorDeParametroIncorreto(HttpMessageNotReadableException ex) {

        ErrorDTO er = ErrorDTO.from(
                HttpStatus.BAD_REQUEST,
                "Dados inválidos",
                DetalheErroDTO.obterListaDetalhes(null, "JSON malformado ou ilegível!"));

        Throwable cause = ex.getCause();

        if (cause instanceof InvalidFormatException ife) {
            String campo = ife.getPath().stream()
                    .map(f -> f.getPropertyName() != null ? f.getPropertyName() : "[" + f.getIndex() + "]")
                    .collect(Collectors.joining("."));

            String mensagem = " Valor invalido '" + ife.getValue() + "'";
            if (ife.getTargetType().isEnum()) {
                String valorEsperado = Arrays.toString(ife.getTargetType().getEnumConstants());
                mensagem = mensagem + " o valor esperado é" + valorEsperado;
            }

            DetalheErroDTO detalhe = new DetalheErroDTO(
                    campo,
                    mensagem);
            er = er.setDetalhe(detalhe);
        }

        return ResponseEntity.status(er.status()).body(er);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> handlerParametrosInvalidos(MethodArgumentNotValidException ex) {

        Integer ano = Year.now().getValue();

        // Junta todos os erros em uma única DetalheErroDTO (ex: "nome: não deve estar
        // em
        // branco; email: inválido")
        List<DetalheErroDTO> detalhe = ex.getFieldErrors().stream()
                .map(e -> {
                    String field = e.getField();
                    String mensagem = e.getDefaultMessage();
                    if (field.equals("anoLancamento")) {
                        mensagem = mensagem.replaceAll("123456789", ano.toString());
                    }
                    return new DetalheErroDTO(
                            field,
                            mensagem

                );
                }).collect(Collectors.toList());

        ErrorDTO er = ErrorDTO.from(
                HttpStatus.BAD_REQUEST,
                "Dados inválidos",
                detalhe);

        return ResponseEntity.status(er.status()).body(er);
    }

    // Foi utilizado o IllegalArgumentException em vez de ser criada uma classe
    // pois java.lang.IllegalArgumentException é a classe pai (superclasse) e a
    // classe personalizada é a classe filha (subclasse)
    // Quando o Enum.valueOf() falha dentro da biblioteca padrão do Java, o próprio
    // JDK executa throw new IllegalArgumentException("No enum constant ...").
    // Ele instancia diretamente a classe pai (IllegalArgumentException),
    // não a classe filha (SuaExcecao).
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDTO> handlerGeneroIllegal(IllegalArgumentException ex) {

        ErrorDTO er = ErrorDTO.from(
                HttpStatus.BAD_REQUEST,
                "Requisição incorreta",
                DetalheErroDTO.obterListaDetalhes(null, "O parâmetro do genêro informado na URL não existe."));
        return ResponseEntity.status(er.status()).body(er);
    }

    // 3. Fallback genérico para qualquer outra exceção não tratada acima
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> handlerErro500(Exception ex) {

        ErrorDTO er = ErrorDTO.from(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro no servidor",
                DetalheErroDTO.obterListaDetalhes(null, "Erro interno no servidor"));

        return ResponseEntity.status(er.status()).body(er);
    }
}
