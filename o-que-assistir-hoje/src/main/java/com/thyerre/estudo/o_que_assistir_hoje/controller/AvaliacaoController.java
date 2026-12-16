package com.thyerre.estudo.o_que_assistir_hoje.controller;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.thyerre.estudo.o_que_assistir_hoje.dto.AvaliacaoDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.CadastroAvaliacaoDTO;
import com.thyerre.estudo.o_que_assistir_hoje.model.Avaliacao;
import com.thyerre.estudo.o_que_assistir_hoje.service.AvaliacaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/filmes")
public class AvaliacaoController {
    
    private final AvaliacaoService avaliacaoService;

    public AvaliacaoController(AvaliacaoService avaliacaoService) {
        this.avaliacaoService = avaliacaoService;
    }
    
   @Operation(
        summary = "Listar avalições de um filme",
        description = "Retorna lista de avaliações relacionada a um filme."
    )
    @ApiResponses(
        {
            @ApiResponse(responseCode = "200", description = "Retorna lista de avaliações para o filme informado."),
            @ApiResponse(responseCode = "404", description = "Não há filme com o ID informado.")
        }
    )
    @GetMapping("/{id}/avaliacoes")
    public ResponseEntity<List<AvaliacaoDTO>> getAvaliacaoFilme(@PathVariable Long id) {
        List<AvaliacaoDTO> avaliacoes = avaliacaoService.buscarAvalicoesFilme(id);
        return ResponseEntity.ok().body(avaliacoes);
    }

    @Operation(
        summary = "Cadastrar avaliação",
        description = "Cadastra avaliação a um filme e retorna a avaliação cadastrada."
    )
    @ApiResponses(
        {
            @ApiResponse(responseCode = "201", description = "Cadastra avaliação ao filme informado e retorna a avaliação que foi cadastrada."),
            @ApiResponse(responseCode = "400", description = "Os parâmetros informados estão incorretos.")
        }
    )
    @PostMapping("/{id}/avaliacoes")
    public ResponseEntity<AvaliacaoDTO> postAvaliarFilme(@PathVariable Long id, @RequestBody @Valid CadastroAvaliacaoDTO avaliacao) {

        Avaliacao avaliacaoCadastrada =  avaliacaoService.cadastrarAvaliacao(id, avaliacao);
        
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{idAvaliacao}")         
                    .buildAndExpand(avaliacaoCadastrada.getId())
                    .toUri();
        AvaliacaoDTO avaliacaoDTO = AvaliacaoDTO.from(avaliacaoCadastrada);
        return ResponseEntity.created(uri).body(avaliacaoDTO);
    }
    
    
    
}
