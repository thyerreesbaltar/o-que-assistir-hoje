package com.thyerre.estudo.o_que_assistir_hoje.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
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
import com.thyerre.estudo.o_que_assistir_hoje.dto.RankingFilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.model.Filme;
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
    public List<FilmeDTO> getFilmePorGenero(@RequestParam String genero) {
        return filmeService.pegarFilmePorGenero(genero);
    }
    

    @GetMapping("/sorteio")
    public FilmeDTO getFilmeSorteado(@RequestParam(required = false) String genero, @RequestParam(required = false) Integer duracaoMaxima){
        return filmeService.pegarFilmeSorteado(genero, duracaoMaxima);
    }
    
    @GetMapping("/top")
    public ResponseEntity<List<RankingFilmeDTO>> getTopFilmesAvaliacoes(@RequestParam(defaultValue = "5") Integer limite) {
        List<RankingFilmeDTO> ranking =  filmeService.pegarTopFilmes(limite);
        return ResponseEntity.ok().body(ranking);
    }

    @PostMapping
    public ResponseEntity<FilmeDTO> postFilme(@RequestBody @Valid  CadastroFilmeDTO filme) {
        Filme filmeCadastrado = filmeService.cadastrarFilme(filme);
        FilmeDTO filmeDto = FilmeDTO.from(filmeCadastrado);
        URI uri = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(filmeCadastrado.getId())
                    .toUri();
        return ResponseEntity.created(uri).body(filmeDto);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<FilmeDTO> putFilme(@PathVariable Long id, @RequestBody @Valid CadastroFilmeDTO cadastroFilmeDTO) {
        FilmeDTO filmeAtualizado = filmeService.alterarFilme(id, cadastroFilmeDTO);
        return ResponseEntity.ok().body(filmeAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFilme(@PathVariable Long id) {
        filmeService.deletarFilme(id);
        return ResponseEntity.noContent().build();
    }


}
