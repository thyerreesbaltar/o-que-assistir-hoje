package com.thyerre.estudo.o_que_assistir_hoje.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.thyerre.estudo.o_que_assistir_hoje.dto.FilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.service.FilmeService;

import jakarta.validation.Valid;




@RestController
@RequestMapping("/filmes")
public class FilmeController {
    private final FilmeService filmeService;

    public FilmeController(FilmeService filmeService) {
        this.filmeService = filmeService;
    }

    @GetMapping("/{id}")
    public FilmeDTO getFilme(@PathVariable Long id){
        
        return filmeService.pegarFilmePorID(id);
    }

    @GetMapping("")
    public List<FilmeDTO> getMethodName(@RequestParam String genero) {
        return filmeService.pegarFilmePorGenero(genero);
    }
    

    @GetMapping("/sorteio")
    public FilmeDTO getFilmeSorteado(@RequestParam(required = false) String genero, @RequestParam(required = false) Integer duracaoMaxima){
        return filmeService.pegarFilmeSorteado(genero, duracaoMaxima);
    }
    

    @PostMapping
    public ResponseEntity<String> postFilme(@RequestBody @Valid  String entity) {
        //TODO: process POST request
        
        return ResponseEntity.ok("body");
    }
    
}
