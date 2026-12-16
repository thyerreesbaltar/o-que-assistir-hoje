package com.thyerre.estudo.o_que_assistir_hoje.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.thyerre.estudo.o_que_assistir_hoje.dto.AvaliacaoDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.CadastroAvaliacaoDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.DetalheErroDTO;
import com.thyerre.estudo.o_que_assistir_hoje.exception.RecursoNaoEncontradosException;
import com.thyerre.estudo.o_que_assistir_hoje.model.Avaliacao;
import com.thyerre.estudo.o_que_assistir_hoje.model.Filme;
import com.thyerre.estudo.o_que_assistir_hoje.model.Genero;
import com.thyerre.estudo.o_que_assistir_hoje.service.AvaliacaoService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(AvaliacaoController.class)
public class AvaliacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AvaliacaoService avaliacaoService;

    @Test
    void testGetAvaliacaoFilme() throws Exception{
        List<AvaliacaoDTO> avaliacaoDTO = List.of(new AvaliacaoDTO(5, "Teste", LocalDateTime.now()));
       
        when(avaliacaoService.buscarAvalicoesFilme(1L)).thenReturn(avaliacaoDTO);

        mockMvc.perform(get("/filmes/{id}/avaliacoes", 1L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nota").value(avaliacaoDTO.get(0).nota()))
            .andExpect(jsonPath("$[0].comentario").value(avaliacaoDTO.get(0).comentario()))
            .andExpect(jsonPath("$[0].dateTime").value(avaliacaoDTO.get(0).dateTime().toString()));
    }

    @Test
    void testPostAvaliarFilme() throws Exception {
        CadastroAvaliacaoDTO cadastroAvaliacaoDTO = new CadastroAvaliacaoDTO(5, "Comentario teste");
        Filme filme = new Filme("Teste", 2000, Genero.ANIMACAO, 120, "Este é um teste", "https://exemplo.com");
        Avaliacao avaliacao = new Avaliacao(cadastroAvaliacaoDTO.nota(), cadastroAvaliacaoDTO.comentario(), filme);
        AvaliacaoDTO avaliacaoDTO = AvaliacaoDTO.from(avaliacao);

        when(avaliacaoService.cadastrarAvaliacao(1L, cadastroAvaliacaoDTO)).thenReturn(avaliacao);

        mockMvc.perform(post("/filmes/{id}/avaliacoes", 1L)                
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(cadastroAvaliacaoDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nota").value(avaliacaoDTO.nota()))
                .andExpect(jsonPath("$.comentario").value(avaliacaoDTO.comentario()))
                .andExpect(jsonPath("$.dateTime").value(avaliacaoDTO.dateTime()));

    }

    @Test
    void testRetornar400QuandoDadosInvalidosNoPostAvaliarFilme() throws Exception {
        CadastroAvaliacaoDTO cadastroAvaliacaoDTO = new CadastroAvaliacaoDTO(null, "Comentario teste");


        mockMvc.perform(post("/filmes/{id}/avaliacoes", 1L)                
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(cadastroAvaliacaoDTO)))
                .andExpect(status().isBadRequest());

        verify(avaliacaoService,never()).cadastrarAvaliacao(1L, cadastroAvaliacaoDTO); 
    }

       @Test
    void testRetornar404QuandoNãoExisteAvaliacaoFilme() throws Exception{
        // List<AvaliacaoDTO> avaliacaoDTO = List.of(new AvaliacaoDTO(5, "Teste", LocalDateTime.now()));
       
        when(avaliacaoService.buscarAvalicoesFilme(99L)).thenThrow(new RecursoNaoEncontradosException(      
                DetalheErroDTO.obterListaDetalhes(null,  "Filme pesquisado não foi encontrado."),
                "Não encontrado",
                HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/filmes/{id}/avaliacoes", 99L))
            .andExpect(status().isNotFound());
    }
}
