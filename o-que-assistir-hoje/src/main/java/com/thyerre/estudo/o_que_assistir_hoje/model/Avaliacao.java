package com.thyerre.estudo.o_que_assistir_hoje.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Avaliacao {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private Integer nota;
    private String comentario;
    private LocalDateTime dataCriacao;

    @ManyToOne()
    private Filme filme;

    public Avaliacao(){}

    public Avaliacao(Integer nota, String comentario, Filme filme) {
        this.comentario = comentario;
        this.filme = filme;
        this.nota = nota;
    }

    public Integer getNota() {
        return nota;
    }

    public String getComentario() {
        return comentario;
    }

    public Filme getFilme() {
        return filme;
    }
    
    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public Long getId() {
        return id;
    }
    
}
