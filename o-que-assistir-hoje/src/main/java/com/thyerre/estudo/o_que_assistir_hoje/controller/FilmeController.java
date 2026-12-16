package com.thyerre.estudo.o_que_assistir_hoje.controller;

import java.net.URI;
import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/filmes")
@Tag(name = "Filmes", description = "Gerenciamento dos filmes")
public class FilmeController {
    private final FilmeService filmeService;

    public FilmeController(FilmeService filmeService) {
        this.filmeService = filmeService;
    }

    @Operation(
        summary = "Listar filme buscado pelo Id",
        description = "Retorna o filme buscado pelo ID passado na URL."
    )
    @ApiResponses(
        {
            @ApiResponse(responseCode = "200", description = "Pega filme encontrado."),
            @ApiResponse(responseCode = "404", description = "Não há filme com o ID informado.")
        }
    )
    @GetMapping("/{id}")
    public FilmeDTO getFilme(@PathVariable Long id){
        return filmeService.pegarFilmePorID(id);
    }


    @Operation(
        summary = "Listar filme filtrados pelo genêro",
        description = "Retorna o filme pertencente a um determinado gênero."
    )
    @ApiResponses(
        {
            @ApiResponse(responseCode = "200", description = "Retorna lista de filme de determinado genêro."),
            @ApiResponse(responseCode = "404", description = "Não há filme refente ao genêro informado.")
        }
    )
    @GetMapping("")
    public List<FilmeDTO> getFilmePorGenero(@RequestParam String genero) {
        return filmeService.pegarFilmePorGenero(genero);
    }
    
    
    @Operation(
        summary = "Listar filmes",
        description = "Retorna lista de filmes para páginação."
    )
    @ApiResponses(
        {
            @ApiResponse(responseCode = "200", description = "Retorna lista de filmes para páginação."),
        }
    )
    @GetMapping("/todos")
    public ResponseEntity<Page<FilmeDTO>> getPaginacaoFilme(@ParameterObject @PageableDefault(page = 0, size = 10, sort="titulo") Pageable pageable) {
        Page<FilmeDTO> filmePage =  filmeService.pegarFilmePorPaginacao(pageable);
        return ResponseEntity.ok().body(filmePage);
    }

    @Operation(
        summary = "Sortear filme filtrado",
        description = "Retorna o filme sorteado pertencente ou não a um determinado gênero e/ou duração."
    )
    @ApiResponses(
        {
            @ApiResponse(responseCode = "200", description = "Retorna filme sorteado que foi filtrado de acordo com os parâmetros informados."),
            @ApiResponse(responseCode = "404", description = "Não há filme.")
        }
    )
    @GetMapping("/sorteio")
    public FilmeDTO getFilmeSorteado(@RequestParam(required = false) String genero, @RequestParam(required = false) Integer duracaoMaxima){
        return filmeService.pegarFilmeSorteado(genero, duracaoMaxima);
    }
    
    @Operation(
        summary = "Listar melhores filmes",
        description = "Retorna lista com os melhores filmes."
    )
    @ApiResponses(
        {
            @ApiResponse(responseCode = "200", description = "Retorna lista contendo os melhores filmes avaliados."),
        }
    )
    @GetMapping("/top")
    public ResponseEntity<List<RankingFilmeDTO>> getTopFilmesAvaliacoes(@RequestParam(defaultValue = "5") Integer limite) {
        List<RankingFilmeDTO> ranking =  filmeService.pegarTopFilmes(limite);
        return ResponseEntity.ok().body(ranking);
    }

    @Operation(
        summary = "Cadastrar filme",
        description = "Cadastra filme e retorna o filme cadastrado."
    )
    @ApiResponses(
        {
            @ApiResponse(responseCode = "201", description = "Cadastra filme e retorna o filme que foi cadastrado."),
            @ApiResponse(responseCode = "400", description = "Os parâmetros informados estão incorretos.")
        }
    )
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
    
    @Operation(
        summary = "Alterar filme",
        description = "Altera filme e retorna o filme alterado."
    )
    @ApiResponses(
        {
            @ApiResponse(responseCode = "200", description = "Altera filme e retorna o filme com os dados alterados."),
            @ApiResponse(responseCode = "400", description = "Os parâmetros informados estão incorretos.")
        }
    )
    @PutMapping("/{id}")
    public ResponseEntity<FilmeDTO> putFilme(@PathVariable Long id, @RequestBody @Valid CadastroFilmeDTO cadastroFilmeDTO) {
        FilmeDTO filmeAtualizado = filmeService.alterarFilme(id, cadastroFilmeDTO);
        return ResponseEntity.ok().body(filmeAtualizado);
    }

    @Operation(
        summary = "Deletar filme",
        description = "Deleta um filme."
    )
    @ApiResponses(
        {
            @ApiResponse(responseCode = "204", description = "Deleta o filme informado."),
        }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFilme(@PathVariable Long id) {
        filmeService.deletarFilme(id);
        return ResponseEntity.noContent().build();
    }
}
