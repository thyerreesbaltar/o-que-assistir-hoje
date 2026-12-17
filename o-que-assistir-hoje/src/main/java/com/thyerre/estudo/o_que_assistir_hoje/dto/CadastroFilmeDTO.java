package com.thyerre.estudo.o_que_assistir_hoje.dto;


import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.URL;

import com.thyerre.estudo.o_que_assistir_hoje.annotation.DataEntre;
import com.thyerre.estudo.o_que_assistir_hoje.model.Genero;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;


public record CadastroFilmeDTO(
    @NotNull
    @NotBlank
    @Length(max = 150) 
    String titulo,

    @DataEntre(min = 1888) 
    Integer anoLancamento,

    @NotNull 
    Genero genero,
    
    @Positive
    Integer duracaoMinutos,

    String sinopse,

    @URL(protocol = "https", 
    regexp = "^https?://[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(/.*)?$") 
    @NotNull 
    @NotBlank 
    String poster

) {
    public CadastroFilmeDTO {
        if(sinopse == null || sinopse.isBlank()){
            sinopse= "";
        }
    }
}
