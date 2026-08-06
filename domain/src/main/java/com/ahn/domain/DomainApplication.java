package com.ahn.domain;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.ai.autoconfigure.openai.OpenAiAutoConfiguration;

@ComponentScan(basePackages = { "com.ahn.infrastructure", "com.ahn.domain"})
@SpringBootApplication(exclude = {OpenAiAutoConfiguration.class})
public class DomainApplication {

    public static void main(String[] args) {
        SpringApplication.run(DomainApplication.class, args);
    }

}

