package com.thyerre.estudo.o_que_assistir_hoje.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.thyerre.estudo.o_que_assistir_hoje.dto.RankingFilmeDTO;
import com.thyerre.estudo.o_que_assistir_hoje.model.Filme;
import com.thyerre.estudo.o_que_assistir_hoje.model.Genero;


public interface FilmeRepository extends JpaRepository<Filme, Long> {

    @Query("SELECT f FROM Filme f WHERE f.id = :id")
    Filme buscarFilmePorId(Long id);
    List<Filme> findByGenero(Genero genero);
    @Query("SELECT f FROM Filme f ORDER BY function('RANDOM') LIMIT 1")
    Filme buscarTodosFilmes();

    @Query("SELECT f FROM Filme f  WHERE f.genero = :genero ORDER BY function('RANDOM') LIMIT 1")
    Filme buscarFilmesSorteadoPorGenero(Genero genero);

    @Query("SELECT f FROM Filme f WHERE f.duracaoMinutos  <= :duracaoMinutos ORDER BY function('RANDOM') LIMIT 1")
    Filme buscarFilmesSorteadoPorDuracao(Integer duracaoMinutos);

    @Query("SELECT f FROM Filme f WHERE f.genero = :genero AND f.duracaoMinutos  <= :duracaoMinutos ORDER BY function('RANDOM') LIMIT 1")
    Filme buscarFilmesSorteadoPorGeneroEDuracao(Genero genero, Integer duracaoMinutos);

    @Query("SELECT f.titulo, AVG(a.nota), COUNT(a.id) FROM Filme f JOIN f.avaliacoes a GROUP BY f.id, f.titulo ORDER BY AVG(a.nota) DESC LIMIT :quantidadeLimite")
    List<RankingFilmeDTO> buscarTopFilmeAvaliados(Integer quantidadeLimite);

    @Modifying
    @Transactional
    @Query("DELETE FROM Filme f WHERE f.id = :id")
    Integer deletarFilme(Long id);
}
