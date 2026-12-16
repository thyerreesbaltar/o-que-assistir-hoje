package com.thyerre.estudo.o_que_assistir_hoje.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.thyerre.estudo.o_que_assistir_hoje.dto.AvaliacaoDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.CadastroAvaliacaoDTO;
import com.thyerre.estudo.o_que_assistir_hoje.exception.RecursoNaoEncontradosException;
import com.thyerre.estudo.o_que_assistir_hoje.model.Avaliacao;
import com.thyerre.estudo.o_que_assistir_hoje.model.Filme;
import com.thyerre.estudo.o_que_assistir_hoje.model.Genero;
import com.thyerre.estudo.o_que_assistir_hoje.repository.AvaliacaoRepository;
import com.thyerre.estudo.o_que_assistir_hoje.repository.FilmeRepository;

@ExtendWith(MockitoExtension.class)
public class AvaliacaoServiceTest {
    @Mock
    private FilmeRepository filmeRepository;

    @Mock
    private AvaliacaoRepository avaliacaoRepository;

    @InjectMocks
    private AvaliacaoService avaliacaoService;

    @InjectMocks
    private FilmeService filmeService;

    @Test
    void testBuscarAvalicoesFilme() {  
        Filme filme = new Filme("Teste", 2000, Genero.ANIMACAO, 120, "Este é um teste", "https://exemplo.com"); 
        Avaliacao avaliacao = new Avaliacao(10, "Teste", filme);
        AvaliacaoDTO avaliacaoDTO = AvaliacaoDTO.from(avaliacao);


        when(filmeRepository.existsById(1L)).thenReturn(true);
        when(avaliacaoRepository.findByFilmeId(1L)).thenReturn(List.of(avaliacao));

        List<AvaliacaoDTO> result = avaliacaoService.buscarAvalicoesFilme(1L);

        assertNotNull(result);

        assertEquals(avaliacaoDTO.comentario(), result.get(0).comentario());
        assertEquals(avaliacaoDTO.dateTime(), result.get(0).dateTime());
        assertEquals(avaliacaoDTO.nota(), result.get(0).nota());
    }
    


    @Test
    void testCadastrarAvaliacao() {
        Filme filme = new Filme("Teste", 2000, Genero.ANIMACAO, 120, "Este é um teste", "https://exemplo.com");
        CadastroAvaliacaoDTO cadastroAvaliacaoDTO = new CadastroAvaliacaoDTO(10, "Comentario Teste");
        
        when(filmeRepository.buscarFilmePorId(1L)).thenReturn(filme);
        when(avaliacaoRepository.save(any(Avaliacao.class))).thenAnswer(aval -> aval.getArgument(0));
        
        Avaliacao result = avaliacaoService.cadastrarAvaliacao(1L, cadastroAvaliacaoDTO);

        assertNotNull(result);
        assertEquals(cadastroAvaliacaoDTO.comentario(), result.getComentario());
        assertEquals(cadastroAvaliacaoDTO.nota(), result.getNota());
        assertEquals(filme.getId(), result.getFilme().getId());
        assertEquals(filme.getTitulo(), result.getFilme().getTitulo());
    }

    @Test
    @DisplayName("Deve lançar uma exception de filme não encontrado.")
    void testNãoCadastrarAvaliacao() {

        when(filmeRepository.buscarFilmePorId(1L)).thenReturn(null);

        assertThrows(RecursoNaoEncontradosException.class, () -> avaliacaoService.cadastrarAvaliacao(1L, null));
    }
}
