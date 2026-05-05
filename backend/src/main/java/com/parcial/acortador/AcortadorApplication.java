package com.parcial.acortador;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class AcortadorApplication {
    public static void main(String[] args) {
        SpringApplication.run(AcortadorApplication.class, args);
    }
}
