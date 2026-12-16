package com.thyerre.estudo.o_que_assistir_hoje.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.thyerre.estudo.o_que_assistir_hoje.dto.AvaliacaoDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.CadastroAvaliacaoDTO;
import com.thyerre.estudo.o_que_assistir_hoje.dto.DetalheErroDTO;
import com.thyerre.estudo.o_que_assistir_hoje.exception.RecursoNaoEncontradosException;
import com.thyerre.estudo.o_que_assistir_hoje.model.Avaliacao;
import com.thyerre.estudo.o_que_assistir_hoje.model.Filme;
import com.thyerre.estudo.o_que_assistir_hoje.repository.AvaliacaoRepository;
import com.thyerre.estudo.o_que_assistir_hoje.repository.FilmeRepository;

@Service
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;
    private final FilmeRepository filmeRepository;

    public AvaliacaoService(AvaliacaoRepository avaliacaoRepository, FilmeRepository filmeRepository) {
        this.avaliacaoRepository = avaliacaoRepository;
        this.filmeRepository = filmeRepository;
    }

    public List<AvaliacaoDTO> buscarAvalicoesFilme(Long id){
        String mensagem = "Filme pesquisado não foi encontrado.";
        if(filmeRepository.existsById(id)){
            
            List<Avaliacao> avals = avaliacaoRepository.findByFilmeId(id);
            if(!avals.isEmpty()){
                
                List<AvaliacaoDTO> avaliacoes = avals.stream()
                .map(a ->  AvaliacaoDTO.from(a))
                .collect(Collectors.toList());
                
                return avaliacoes;
            }
            mensagem = "Avaliações para filme pesquisado não foram encontradas.";
        }

        throw new RecursoNaoEncontradosException(    
                DetalheErroDTO.obterListaDetalhes(null,  mensagem),
                "Não encontrado",
                HttpStatus.NOT_FOUND);
    }

    @Transactional
    public Avaliacao cadastrarAvaliacao(Long id,CadastroAvaliacaoDTO avaliacaoDTO){
        Filme filme = filmeRepository.buscarFilmePorId(id);
        if(filme != null){

            Avaliacao avaliacao = new Avaliacao(avaliacaoDTO.nota(), avaliacaoDTO.comentario(), filme);
            avaliacao.setDataCriacao(LocalDateTime.now());
            
            return avaliacaoRepository.save(avaliacao);
        }else {
            throw new RecursoNaoEncontradosException(    
                DetalheErroDTO.obterListaDetalhes(null,  "Filme selecionado não foi encontrado."),
                "Não encontrado",
                HttpStatus.NOT_FOUND);
        }
    }
}
