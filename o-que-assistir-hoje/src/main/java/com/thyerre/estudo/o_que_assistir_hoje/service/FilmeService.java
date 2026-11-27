package com.thyerre.estudo.o_que_assistir_hoje.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.thyerre.estudo.o_que_assistir_hoje.dto.FilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.exception.FilmesNaoEncontradosException;
import com.thyerre.estudo.o_que_assistir_hoje.model.Filme;
import com.thyerre.estudo.o_que_assistir_hoje.model.Genero;
import com.thyerre.estudo.o_que_assistir_hoje.repository.FilmeRepository;

@Service
public class FilmeService {
    private final FilmeRepository filmeRepository;

    
    public FilmeService(FilmeRepository FilmeRepository) {
        this.filmeRepository = FilmeRepository;
    }

    public FilmeDTO pegarFilmePorID(Long id){
        Optional<Filme> filme = filmeRepository.findById(id);

        if(filme.isPresent()){
            return FilmeDTO.from(filme.get());
        }

        throw new FilmesNaoEncontradosException();
    }

    public List<FilmeDTO> pegarFilmePorGenero(String genero){
        Genero gen = Genero.valueOf(genero);

        List<Filme> filmes = filmeRepository.findByGenero(gen);
        if(!filmes.isEmpty()){
            List<FilmeDTO> filmesDTO = filmes.stream().map(f -> FilmeDTO.from(f)).collect(Collectors.toList());
            return filmesDTO;
        }
        throw new FilmesNaoEncontradosException();
    }    
    
    public FilmeDTO pegarFilmeSorteado(String genero, Integer duracaoMaxima) {

        Filme filme;

        if (genero != null && duracaoMaxima != null) {

            Genero gen = Genero.valueOf(genero);
            filme = filmeRepository.buscarFilmesSorteadoPorGeneroEDuracao(gen, duracaoMaxima);

        } else if (genero != null) {

            Genero gen = Genero.valueOf(genero);
            filme = filmeRepository.buscarFilmesSorteadoPorGenero(gen);

        } else if (duracaoMaxima != null) {

            filme = filmeRepository.buscarFilmesSorteadoPorDuracao(duracaoMaxima);

        } else {

            filme = filmeRepository.buscarTodosFilmes();

        }

        return FilmeDTO.from(filme);

    }
}
