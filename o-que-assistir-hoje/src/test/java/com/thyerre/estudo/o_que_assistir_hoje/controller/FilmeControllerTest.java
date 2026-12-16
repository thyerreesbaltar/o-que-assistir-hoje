package com.thyerre.estudo.o_que_assistir_hoje.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.thyerre.estudo.o_que_assistir_hoje.dto.CadastroFilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.DetalheErroDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.FilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.RankingFilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.exception.RecursoNaoEncontradosException;
import com.thyerre.estudo.o_que_assistir_hoje.model.Filme;
import com.thyerre.estudo.o_que_assistir_hoje.model.Genero;
import com.thyerre.estudo.o_que_assistir_hoje.service.FilmeService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(FilmeController.class)
public class FilmeControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private FilmeService filmeService;

        @Test
        void testGetFilme() throws Exception {
                FilmeDTO filmeDTO = new FilmeDTO(
                                "Teste Filme",
                                2010,
                                Genero.ACAO,
                                120,
                                "Filme de teste",
                                "https://testefilme.com");

                when(filmeService.pegarFilmePorID(1L)).thenReturn(filmeDTO);

                mockMvc.perform(get("/filmes/{id}", 1L))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.titulo").value(filmeDTO.titulo()))
                                .andExpect(jsonPath("$.anoLancamento").value(filmeDTO.anoLancamento()));
        }

        @Test
        void testRetornar404QuandoNãoExistirFilme() throws Exception {

                when(filmeService.pegarFilmePorID(99L)).thenThrow(new RecursoNaoEncontradosException(
                                DetalheErroDTO.obterListaDetalhes(null, "Filme pesquisado não foi encontrado."),
                                "Não encontrado",
                                HttpStatus.NOT_FOUND));

                mockMvc.perform(get("/filmes/{id}", 99L))
                                .andExpect(status().isNotFound());
        }

        @Test
        void testGetFilmePorGenero() throws Exception {
                FilmeDTO filmeDTO = new FilmeDTO(
                                "Teste Filme",
                                2010,
                                Genero.ACAO,
                                120,
                                "Filme de teste",
                                "https://testefilme.com");
                List<FilmeDTO> filmes = List.of(filmeDTO);

                when(filmeService.pegarFilmePorGenero("Acao")).thenReturn(filmes);

                mockMvc.perform(get("/filmes").param("genero", "Acao"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].titulo").value(filmes.get(0).titulo()))
                                .andExpect(jsonPath("$[0].anoLancamento").value(filmes.get(0).anoLancamento()));
        }

        @Test
        void testGetFilmeSorteado() throws Exception {
                FilmeDTO filmeDTO = new FilmeDTO(
                                "Teste Filme",
                                2010,
                                Genero.ACAO,
                                120,
                                "Filme de teste",
                                "https://testefilme.com");
                String duracaoMaxima = "120";
                String genero = "Acao";

                when(filmeService.pegarFilmeSorteado(null, null)).thenReturn(filmeDTO);
                when(filmeService.pegarFilmeSorteado("Acao", null)).thenReturn(filmeDTO);
                when(filmeService.pegarFilmeSorteado(null, 120)).thenReturn(filmeDTO);
                when(filmeService.pegarFilmeSorteado("Acao", 120)).thenReturn(filmeDTO);

                // Valida quando não ha filtragem nos filmes sorteados
                mockMvc.perform(get("/filmes/sorteio")
                                .param("genero", (String) null)
                                .param("duracaoMaxima", (String) null))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.titulo").value(filmeDTO.titulo()))
                                .andExpect(jsonPath("$.anoLancamento").value(filmeDTO.anoLancamento()));

                // Valida quando ha filtragem de genero para os filmes sorteados

                mockMvc.perform(get("/filmes/sorteio")
                                .param("genero", genero)
                                .param("duracaoMaxima", (String) null))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.titulo").value(filmeDTO.titulo()))
                                .andExpect(jsonPath("$.anoLancamento").value(filmeDTO.anoLancamento()));

                // Valida quando ha filtragem de duração para os filmes sorteados
                mockMvc.perform(get("/filmes/sorteio")
                                .param("genero", (String) null)
                                .param("duracaoMaxima", duracaoMaxima))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.titulo").value(filmeDTO.titulo()))
                                .andExpect(jsonPath("$.anoLancamento").value(filmeDTO.anoLancamento()));

                // Valida quando ha filtragem de genero e duração para os filmes sorteados
                mockMvc.perform(get("/filmes/sorteio")
                                .param("genero", genero)
                                .param("duracaoMaxima", duracaoMaxima))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.titulo").value(filmeDTO.titulo()))
                                .andExpect(jsonPath("$.anoLancamento").value(filmeDTO.anoLancamento()));

                // 3. Garante que todas as 4 assinaturas foram realmente invocadas no Service
                verify(filmeService).pegarFilmeSorteado(null, null);
                verify(filmeService).pegarFilmeSorteado(genero, null);
                verify(filmeService).pegarFilmeSorteado(null, Integer.parseInt(duracaoMaxima));
                verify(filmeService).pegarFilmeSorteado(genero, Integer.parseInt(duracaoMaxima));
        }

        @Test
        void testGetTopFilmesAvaliacoes() throws Exception {
                List<RankingFilmeDTO> rankings = List.of(
                                new RankingFilmeDTO("Teste", 5.0, 2L));
                String limite = "1";
                when(filmeService.pegarTopFilmes(1)).thenReturn(rankings);

                mockMvc.perform(get("/filmes/top")
                                .param("limite", limite))
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].titulo").value(rankings.get(0).titulo()))
                                .andExpect(jsonPath("$[0].media").value(rankings.get(0).media()))
                                .andExpect(jsonPath("$[0].totalAvaliacoes").value(rankings.get(0).totalAvaliacoes()));

        }

        @Test
        void testPostFilme() throws Exception {
                CadastroFilmeDTO cadastroFilmeDTO = new CadastroFilmeDTO("Teste", 2000, Genero.ACAO, 120,
                                "Teste cadastro",
                                "https://testecadastro.com");
                Filme filme = new Filme(
                                cadastroFilmeDTO.titulo(),
                                cadastroFilmeDTO.anoLancamento(),
                                cadastroFilmeDTO.genero(),
                                cadastroFilmeDTO.duracaoMinutos(),
                                cadastroFilmeDTO.sinopse(),
                                cadastroFilmeDTO.poster());

                FilmeDTO filmeDTO = FilmeDTO.from(filme);

                when(filmeService.cadastrarFilme(cadastroFilmeDTO)).thenReturn(filme);

                mockMvc.perform(post("/filmes")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(cadastroFilmeDTO)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.titulo").value(filmeDTO.titulo()))
                                .andExpect(jsonPath("$.anoLancamento").value(filmeDTO.anoLancamento()))
                                .andExpect(jsonPath("$.duracaoMinutos").value(filmeDTO.duracaoMinutos()))
                                .andExpect(jsonPath("$.genero").value(filmeDTO.genero().toString()))
                                .andExpect(jsonPath("$.sinopse").value(filmeDTO.sinopse()))
                                .andExpect(jsonPath("$.poster").value(filmeDTO.poster()));
        }

        @Test
        void testRetornar400QuandoDadosInvalidosNoPostFilme() throws Exception {
                CadastroFilmeDTO cadastroFilmeDTO = new CadastroFilmeDTO(null, 2000, Genero.ACAO, 120, "Teste cadastro",
                                "https://testecadastro.com");

                mockMvc.perform(post("/filmes", 1L)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(cadastroFilmeDTO)))
                                .andExpect(status().isBadRequest());

                verify(filmeService, never()).cadastrarFilme(cadastroFilmeDTO);
        }

        @Test
        void testPutFilme() throws Exception {
                CadastroFilmeDTO cadastroFilmeDTO = new CadastroFilmeDTO("Teste", 2000, Genero.ACAO, 120,
                                "Teste cadastro",
                                "https://testecadastro.com");

                FilmeDTO filmeDTO = new FilmeDTO(
                                cadastroFilmeDTO.titulo(),
                                cadastroFilmeDTO.anoLancamento(),
                                cadastroFilmeDTO.genero(),
                                cadastroFilmeDTO.duracaoMinutos(),
                                cadastroFilmeDTO.sinopse(),
                                cadastroFilmeDTO.poster());

                when(filmeService.alterarFilme(1L, cadastroFilmeDTO)).thenReturn(filmeDTO);

                mockMvc.perform(put("/filmes/{id}", 1L)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(cadastroFilmeDTO)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.titulo").value(filmeDTO.titulo()))
                                .andExpect(jsonPath("$.anoLancamento").value(filmeDTO.anoLancamento()))
                                .andExpect(jsonPath("$.duracaoMinutos").value(filmeDTO.duracaoMinutos()))
                                .andExpect(jsonPath("$.genero").value(filmeDTO.genero().toString()))
                                .andExpect(jsonPath("$.sinopse").value(filmeDTO.sinopse()))
                                .andExpect(jsonPath("$.poster").value(filmeDTO.poster()));
        }

        @Test
        void testDeleteFilme() throws Exception {
                doNothing().when(filmeService).deletarFilme(1L);

                mockMvc.perform(delete("/filmes/{id}", 1L))
                                .andExpect(status().isNoContent());

                verify(filmeService, times(1)).deletarFilme(1L);
        }
}
