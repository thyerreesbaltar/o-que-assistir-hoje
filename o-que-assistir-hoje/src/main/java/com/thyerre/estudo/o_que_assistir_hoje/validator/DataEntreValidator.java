package com.thyerre.estudo.o_que_assistir_hoje.validator;

import java.time.Year;

import com.thyerre.estudo.o_que_assistir_hoje.annotation.DataEntre;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DataEntreValidator implements ConstraintValidator<DataEntre, Integer> {
    private Integer minData;
    private Integer maxData;

    @Override
    public void initialize(DataEntre data){
        this.minData = data.min();
        this.maxData = data.max();
    }

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context){
        if(value == null){
            return true;
        }


        Integer dataMAxima = maxData != 123456789? maxData : Year.now().getValue();

        return value >= minData && value <= dataMAxima;
    }

}
