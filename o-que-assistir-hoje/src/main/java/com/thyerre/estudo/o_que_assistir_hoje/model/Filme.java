package com.thyerre.estudo.o_que_assistir_hoje.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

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
}
