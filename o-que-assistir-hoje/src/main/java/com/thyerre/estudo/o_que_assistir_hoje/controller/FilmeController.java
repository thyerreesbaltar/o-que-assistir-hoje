package com.thyerre.estudo.o_que_assistir_hoje.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.thyerre.estudo.o_que_assistir_hoje.dto.CadastroFilmeDTO;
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
    @Transactional
    public ResponseEntity<String> postFilme(@RequestBody @Valid  CadastroFilmeDTO filme) {
        Long id = filmeService.cadastrarFilme(filme);
        URI uri = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(id)
                    .toUri();
        return ResponseEntity.created(uri).body("Filme cadastrado com sucesso!");
    }
    
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<String> putFilme(@PathVariable Long id, @RequestBody @Valid CadastroFilmeDTO cadastroFilmeDTO) {
        filmeService.alterarFilme(id, cadastroFilmeDTO);
        return ResponseEntity.ok().body("Alteração salva com sucesso!");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFilme(@PathVariable @Valid Long id) {
        filmeService.deletarFilme(id);
        return ResponseEntity.noContent().build();
    }
}
