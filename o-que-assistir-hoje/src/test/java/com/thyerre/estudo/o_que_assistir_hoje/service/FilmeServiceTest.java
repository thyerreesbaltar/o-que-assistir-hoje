package com.thyerre.estudo.o_que_assistir_hoje.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.thyerre.estudo.o_que_assistir_hoje.dto.CadastroFilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.FilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.RankingFilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.exception.RecursoNaoEncontradosException;
import com.thyerre.estudo.o_que_assistir_hoje.model.Filme;
import com.thyerre.estudo.o_que_assistir_hoje.model.Genero;
import com.thyerre.estudo.o_que_assistir_hoje.repository.FilmeRepository;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class FilmeServiceTest {
    @Mock
    private FilmeRepository filmeRepository;

    @InjectMocks
    private FilmeService filmeService;

    @Test
    @DisplayName("Deve retornar o filme buscado pelo id.")
    void testPegarFilmePorID() {
        Filme filme = new Filme("Teste", 2000, Genero.ANIMACAO, 120, "Este é um teste", "https://exemplo.com");

        when(filmeRepository.findById(1L)).thenReturn(Optional.of(filme));

        FilmeDTO result = filmeService.pegarFilmePorID(1L);

        validacaoPadraoParaRetornoFilme(filme, result);
    }

    // Corrigir
    @Test
    void testAlterarFilme() {
        Filme filme = new Filme("Teste", 2000, Genero.ANIMACAO, 120, "Este é um teste", "https://exemplo.com");
        CadastroFilmeDTO alter = new CadastroFilmeDTO("Teste 2", 2000, Genero.ANIMACAO, 120, "Este é um teste",
                "https://exemplo.com");

        when(filmeRepository.buscarFilmePorId(1L)).thenReturn(filme);
        when(filmeRepository.save(any(Filme.class))).thenAnswer(film -> film.getArgument(0));
        when(filmeRepository.existsById(1L)).thenReturn(true);

        FilmeDTO result = filmeService.alterarFilme(1L, alter);

        validacaoPadraoParaCadastroFilme(alter, result);
    }

    @Test
    void testCadastrarFilme() {
        CadastroFilmeDTO filmeEntrada = new CadastroFilmeDTO("Teste", 2000, Genero.ANIMACAO, 120, "Este é um teste",
                "https://exemplo.com");

        when(filmeRepository.save(any(Filme.class))).thenAnswer(film -> film.getArgument(0));

        Filme result = filmeService.cadastrarFilme(filmeEntrada);
        FilmeDTO resultDTO = FilmeDTO.from(result);

        validacaoPadraoParaCadastroFilme(filmeEntrada, resultDTO);
    }

    @Test
    void testDeletarFilme() {
        when(filmeRepository.deletarFilme(1L)).thenReturn(1);

        assertDoesNotThrow(() -> filmeService.deletarFilme(1L));

        verify(filmeRepository).deletarFilme(1L);
    }

    // CHECAR ESSE TESTE
    @Test
    void testPegarFilmePorGenero() {
        List<Filme> filmes = List.of(
                new Filme("Teste", 2000, Genero.ANIMACAO, 120, "Este é um teste", "https://exemplo.com"));
        when(filmeRepository.findByGenero(Genero.ANIMACAO)).thenReturn(filmes);

        String genero = Genero.ANIMACAO.toString();

        List<FilmeDTO> result = filmeService.pegarFilmePorGenero(genero);

        result.forEach((filmeDTO) -> {
            assertEquals(Genero.ANIMACAO, filmeDTO.genero());
        });
        assertEquals(1, result.size());
        validacaoPadraoParaRetornoFilme(filmes.get(0), result.get(0));
    }

    @Test
    @DisplayName("Deve retornar o filme sorteado.")
    void testPegarFilmeSorteado() {
        Filme filmeTodos = new Filme("Teste", 2000, Genero.ANIMACAO, 120, "Este é um teste", "https://exemplo.com");
        when(filmeRepository.buscarTodosFilmes()).thenReturn(filmeTodos);

        FilmeDTO resultTodosFilmes = filmeService.pegarFilmeSorteado(null, null);

        validacaoPadraoParaRetornoFilme(filmeTodos, resultTodosFilmes);
    }

    @Test
    @DisplayName("Deve retornar o filme sorteado de um determinado genero.")
    void testPegarFilmeSorteadoFiltrandoGenero() {
        Filme filmeFiltrandoGenero = new Filme("Teste 2", 1990, Genero.COMEDIA, 128, "Este é um teste 2",
                "https://exemplo2.com");

        when(filmeRepository.buscarFilmesSorteadoPorGenero(Genero.COMEDIA)).thenReturn(filmeFiltrandoGenero);

        FilmeDTO resultFiltrandoGenero = filmeService.pegarFilmeSorteado(Genero.COMEDIA.toString(), null);

        validacaoPadraoParaRetornoFilme(filmeFiltrandoGenero, resultFiltrandoGenero);

    }

    @Test
    @DisplayName("Deve retornar o filme sorteado de uma determinada duração.")
    void testPegarFilmeSorteadoFiltrandoDuracao() {
        Filme filmeFiltrandoDuracao = new Filme("Teste 3", 2020, Genero.DRAMA, 130, "Este é um teste 3",
                "https://exemplo3.com");

        when(filmeRepository.buscarFilmesSorteadoPorDuracao(2020)).thenReturn(filmeFiltrandoDuracao);

        FilmeDTO resultFiltrandoDuracao = filmeService.pegarFilmeSorteado(null, 2020);

        validacaoPadraoParaRetornoFilme(filmeFiltrandoDuracao, resultFiltrandoDuracao);

    }

    @Test
    @DisplayName("Deve retornar o filme sorteado de um determinado genero e duração.")
    void testPegarFilmeSorteadoFiltrandoGeneroDuracao() {
        Filme filmeFiltrandoGeneroDuracao = new Filme("Teste 4", 2010, Genero.TERROR, 150, "Este é um teste 4",
                "https://exemplo4.com");

        when(filmeRepository.buscarFilmesSorteadoPorGeneroEDuracao(Genero.ACAO, 2000))
                .thenReturn(filmeFiltrandoGeneroDuracao);

        FilmeDTO resultFiltrandoGeneroDuracao = filmeService.pegarFilmeSorteado(Genero.ACAO.toString(), 2000);

        validacaoPadraoParaRetornoFilme(filmeFiltrandoGeneroDuracao, resultFiltrandoGeneroDuracao);

    }

    @Test
    @DisplayName("Deve retornar uma exception de filme não encontrado.")
    void testNãoRetornarFilmeSorteado() {

        when(filmeRepository.buscarTodosFilmes()).thenReturn(null);

        assertThrows(RecursoNaoEncontradosException.class, () -> filmeService.pegarFilmeSorteado(null, null));
    }


    @Test
    void testPegarTopFilmes() {
        Double media = 1.0;
        RankingFilmeDTO rankingFilme = new RankingFilmeDTO("Teste", media, 1L);
        List<RankingFilmeDTO> listRanking = List.of(rankingFilme);
        when(filmeRepository.buscarTopFilmeAvaliados(1)).thenReturn(listRanking);

        List<RankingFilmeDTO> resultFiltrandoGeneroDuracao = filmeService.pegarTopFilmes(1);

        assertEquals(listRanking.get(0).titulo(), resultFiltrandoGeneroDuracao.get(0).titulo());
        assertEquals(listRanking.get(0).media(), resultFiltrandoGeneroDuracao.get(0).media());
        assertEquals(listRanking.get(0).totalAvaliacoes(), resultFiltrandoGeneroDuracao.get(0).totalAvaliacoes());
    }

    private void validacaoPadraoParaRetornoFilme(Filme filme, FilmeDTO filmeDTO) {
        assertNotNull(filmeDTO);
        assertEquals(filme.getTitulo(), filmeDTO.titulo());
        assertEquals(filme.getAnoLancamento(), filmeDTO.anoLancamento());
        assertEquals(filme.getDuracaoMinutos(), filmeDTO.duracaoMinutos());
        assertEquals(filme.getGenero(), filmeDTO.genero());
        assertEquals(filme.getSinopse(), filmeDTO.sinopse());
        assertEquals(filme.getPoster(), filmeDTO.poster());
    }

    private void validacaoPadraoParaCadastroFilme(CadastroFilmeDTO cadastroFilmeDTO, FilmeDTO filmeDTO) {
        assertNotNull(filmeDTO);
        assertEquals(cadastroFilmeDTO.titulo(), filmeDTO.titulo());
        assertEquals(cadastroFilmeDTO.anoLancamento(), filmeDTO.anoLancamento());
        assertEquals(cadastroFilmeDTO.duracaoMinutos(), filmeDTO.duracaoMinutos());
        assertEquals(cadastroFilmeDTO.genero(), filmeDTO.genero());
        assertEquals(cadastroFilmeDTO.sinopse(), filmeDTO.sinopse());
        assertEquals(cadastroFilmeDTO.poster(), filmeDTO.poster());
    }
}
