package com.thyerre.estudo.o_que_assistir_hoje.model;

import java.util.Set;

import com.thyerre.estudo.o_que_assistir_hoje.dto.CadastroFilmeDTO;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Filme {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private Integer anoLancamento;
    
    @Enumerated(EnumType.STRING)
    private Genero genero;
    private Integer duracaoMinutos;
    private String sinopse;
    private String poster;

    @OneToMany(mappedBy="filme", fetch = FetchType.LAZY)
    private  Set<Avaliacao> avaliacoes;
    
    public Filme(){}

    public Filme(String titulo, Integer anoLancamento, Genero genero, Integer duracaoMinutos, String sinopse,String poster) {
        this.titulo = titulo;
        this.anoLancamento = anoLancamento;
        this.genero = genero;
        this.duracaoMinutos = duracaoMinutos;
        this.sinopse = sinopse;
        this.poster = poster;
    }
    
    public void alterarFilme(CadastroFilmeDTO alteraFilme){
        this.titulo = alteraFilme.titulo();
        this.anoLancamento = alteraFilme.anoLancamento();
        this.genero = alteraFilme.genero();
        this.duracaoMinutos = alteraFilme.duracaoMinutos();
        this.sinopse = alteraFilme.sinopse();
        this.poster = alteraFilme.poster();
    }
    public Long getId() {
        return id;
    }
    public String getTitulo() {
        return titulo;
    }
    public Integer getAnoLancamento() {
        return anoLancamento;
    }
    public Genero getGenero() {
        return genero;
    }
    public Integer getDuracaoMinutos() {
        return duracaoMinutos;
    }
    public String getSinopse() {
        return sinopse;
    }
    public String getPoster() {
        return poster;
    } 

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setAnoLancamento(Integer anoLancamento) {
        this.anoLancamento = anoLancamento;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public void setDuracaoMinutos(Integer duracaoMinutos) {
        this.duracaoMinutos = duracaoMinutos;
    }

    public void setSinopse(String sinopse) {
        this.sinopse = sinopse;
    }

    public void setPoster(String poster) {
        this.poster = poster;
    }
}
