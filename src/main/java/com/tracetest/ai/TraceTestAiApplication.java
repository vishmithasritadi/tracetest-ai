package com.tracetest.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the TraceTest AI application.
 * Annotated with @SpringBootApplication which enables:
 * - @Configuration: tags the class as a source of bean definitions
 * - @EnableAutoConfiguration: tells Spring Boot to start adding beans based on classpath settings
 * - @ComponentScan: tells Spring to look for components, configurations, and services in the com.tracetest.ai package
 */
@SpringBootApplication
public class TraceTestAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TraceTestAiApplication.class, args);
    }
}
