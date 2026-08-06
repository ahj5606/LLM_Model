package com.ahn.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.ai.autoconfigure.openai.OpenAiAutoConfiguration;

/**
 * web 서브 프로젝트의 스프링 부트 애플리케이션 진입점 클래스입니다.
 * com.ahn 패키지 내의 모든 컴포넌트(infrastructure, domain, web)를 스캔합니다.
 */
@ComponentScan(basePackages = { "com.ahn.infrastructure", "com.ahn.domain", "com.ahn.web" })
@SpringBootApplication(exclude = {OpenAiAutoConfiguration.class})
public class WebApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebApplication.class, args);
    }
}
