package com.thyerre.estudo.o_que_assistir_hoje.model;

import jakarta.persistence.Entity;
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
    private Genero genero;
    private Integer duracaoMinutos;
    private String sinopse;
    private String poster; 
}
