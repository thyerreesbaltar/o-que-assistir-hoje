package com.thyerre.estudo.o_que_assistir_hoje.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.thyerre.estudo.o_que_assistir_hoje.model.Avaliacao;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long>{
    List<Avaliacao> findByFilmeId(Long id);
}
