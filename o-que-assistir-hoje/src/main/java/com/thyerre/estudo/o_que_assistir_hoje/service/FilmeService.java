package com.thyerre.estudo.o_que_assistir_hoje.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.thyerre.estudo.o_que_assistir_hoje.dto.CadastroFilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.DetalheErroDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.FilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.RankingFilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.exception.RecursoNaoEncontradosException;
import com.thyerre.estudo.o_que_assistir_hoje.model.Filme;
import com.thyerre.estudo.o_que_assistir_hoje.model.Genero;
import com.thyerre.estudo.o_que_assistir_hoje.repository.FilmeRepository;

@Service
public class FilmeService {
    private final FilmeRepository filmeRepository;

    private final List<DetalheErroDTO> detalheFilmeNãoEncontrado = DetalheErroDTO.obterListaDetalhes(null,
            "Filme pesquisado não foi encontrado.");

    public FilmeService(FilmeRepository FilmeRepository) {
        this.filmeRepository = FilmeRepository;
    }

    public FilmeDTO pegarFilmePorID(Long id) {
        Optional<Filme> filme = filmeRepository.findById(id);

        if (filme.isPresent()) {
            return FilmeDTO.from(filme.get());
        }

        throw new RecursoNaoEncontradosException(
                detalheFilmeNãoEncontrado,
                "Não encontrado",
                HttpStatus.NOT_FOUND);
    }

    public List<FilmeDTO> pegarFilmePorGenero(String genero) {
        Genero gen = Genero.valueOf(genero);

        List<Filme> filmes = filmeRepository.findByGenero(gen);
        if (!filmes.isEmpty()) {
            List<FilmeDTO> filmesDTO = filmes.stream().map(FilmeDTO::from).collect(Collectors.toList());
            return filmesDTO;
        }

        throw new RecursoNaoEncontradosException(
                detalheFilmeNãoEncontrado,
                "Não encontrado",
                HttpStatus.NOT_FOUND);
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

        if (filme != null) {
            return FilmeDTO.from(filme);
        }

        throw new RecursoNaoEncontradosException(
                detalheFilmeNãoEncontrado,
                "Não encontrado",
                HttpStatus.NOT_FOUND);

    }

    public List<RankingFilmeDTO> pegarTopFilmes(Integer quantidadeLimite) {
        List<RankingFilmeDTO> ranking = filmeRepository.buscarTopFilmeAvaliados(quantidadeLimite);
        return ranking;
    }

    public Page<FilmeDTO> pegarFilmePorPaginacao(Pageable pageable) {
        return filmeRepository.findAll(pageable).map(FilmeDTO::from);
    }

    @Transactional
    public Filme cadastrarFilme(CadastroFilmeDTO filmeCadastrar) {
        Filme filme = new Filme(
                filmeCadastrar.titulo(),
                filmeCadastrar.anoLancamento(),
                filmeCadastrar.genero(),
                filmeCadastrar.duracaoMinutos(),
                filmeCadastrar.sinopse(),
                filmeCadastrar.poster());

        Filme filmeCadastrado = filmeRepository.save(filme);
        return filmeCadastrado;
    }

    @Transactional
    public FilmeDTO alterarFilme(Long id, CadastroFilmeDTO cadastroFilmeDTO) {
        if (filmeRepository.existsById(id)) {

            Filme filme = filmeRepository.buscarFilmePorId(id);

            filme.alterarFilme(cadastroFilmeDTO);

            return FilmeDTO.from(filmeRepository.save(filme));
        }
        
        throw new RecursoNaoEncontradosException(
                detalheFilmeNãoEncontrado,
                "Não encontrado",
                HttpStatus.NOT_FOUND);

    }

    public void deletarFilme(Long id) {
        Integer quantidadeFilmeDeletado = filmeRepository.deletarFilme(id);

        if (quantidadeFilmeDeletado == 0) {
            throw new RecursoNaoEncontradosException(
                    detalheFilmeNãoEncontrado,
                    "Não encontrado",
                    HttpStatus.NOT_FOUND);
        }
    }

}
