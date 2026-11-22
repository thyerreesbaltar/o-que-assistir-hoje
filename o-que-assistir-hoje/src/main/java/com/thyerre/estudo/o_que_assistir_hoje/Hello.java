package com.thyerre.estudo.o_que_assistir_hoje;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
public class Hello {

    @GetMapping("/hello")
    public String getMethodName() {
        return "Hello world!!";
    }
    
}
