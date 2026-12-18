package com.sodaweb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// @EnableScheduling activa las tareas programadas (cierre diario automático)
@SpringBootApplication
@EnableScheduling
public class SodaWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(SodaWebApplication.class, args);
    }

}
