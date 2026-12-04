package com.thyerre.estudo.o_que_assistir_hoje.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.Year;

import com.thyerre.estudo.o_que_assistir_hoje.validator.DataEntreValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DataEntreValidator.class)
public @interface DataEntre {
    String message() default "Data informada deve estar entre {min} e {max}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    int min();
    int max() default 123456789;

    // private Static final Integer YEAR = Year.now().getValue();
}
    // private  final Integer YEAR = Year.now().getValue();
