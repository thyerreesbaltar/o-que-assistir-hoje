package com.thyerre.estudo.o_que_assistir_hoje.service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.thyerre.estudo.o_que_assistir_hoje.dto.CadastroFilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.DetalheErroDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.FilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.exception.FilmesNaoEncontradosException;
import com.thyerre.estudo.o_que_assistir_hoje.model.Filme;
import com.thyerre.estudo.o_que_assistir_hoje.model.Genero;
import com.thyerre.estudo.o_que_assistir_hoje.repository.FilmeRepository;

@Service
public class FilmeService {
    private final FilmeRepository filmeRepository;

    private final List<DetalheErroDTO> detalheFilmeNãoEncontrado = Arrays.asList(new DetalheErroDTO(null, "Filme pesquisado não foi encontrado."));
    private final LocalDateTime dateTime = LocalDateTime.now();
   
    public FilmeService(FilmeRepository FilmeRepository) {
        this.filmeRepository = FilmeRepository;
    }

    public FilmeDTO pegarFilmePorID(Long id) {
        Optional<Filme> filme = filmeRepository.findById(id);

        if (filme.isPresent()) {
            return FilmeDTO.from(filme.get());
        }

        throw new FilmesNaoEncontradosException(
                detalheFilmeNãoEncontrado,
                "Não encontrado",
                HttpStatus.NOT_FOUND,
                dateTime);
    }

    public List<FilmeDTO> pegarFilmePorGenero(String genero) {
        Genero gen = Genero.valueOf(genero);

        List<Filme> filmes = filmeRepository.findByGenero(gen);
        if (!filmes.isEmpty()) {
            List<FilmeDTO> filmesDTO = filmes.stream().map(f -> FilmeDTO.from(f)).collect(Collectors.toList());
            return filmesDTO;
        }
        throw new FilmesNaoEncontradosException(
                detalheFilmeNãoEncontrado,
                "Não encontrado",
                HttpStatus.NOT_FOUND,
                dateTime);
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

    public Long cadastrarFilme(CadastroFilmeDTO filmeCadastrar) {
        Filme filme = new Filme(
                filmeCadastrar.titulo(),
                filmeCadastrar.anoLancamento(),
                filmeCadastrar.genero(),
                filmeCadastrar.duracaoMinutos(),
                filmeCadastrar.sinopse(),
                filmeCadastrar.poster());

        Filme filmeCadastrado = filmeRepository.save(filme);
        return filmeCadastrado.getId();
    }

    public void alterarFilme(Long id, CadastroFilmeDTO cadastroFilmeDTO) {
        Filme filme = filmeRepository.buscarFilmePorId(id);

        filme.alterarFilme(cadastroFilmeDTO);

        filmeRepository.save(filme);

    }

    public void deletarFilme(Long id) {
        Integer quantidadeFilmeDeletado = filmeRepository.deletarFilme(id);
        if (quantidadeFilmeDeletado == 0) {
            throw new FilmesNaoEncontradosException(
                    detalheFilmeNãoEncontrado,
                    "Não encontrado",
                    HttpStatus.NOT_FOUND,
                    dateTime);
        }
    }

}
