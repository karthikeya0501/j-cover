package com.jcover;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * JCoverApplication
 * The Spring Boot entry point for the J-Cover REST API.
 * Main.java stays as it is - that is the test driver for the engine.
 * This class starts the web server instead.
 */
@SpringBootApplication
public class JCoverApplication {

    public static void main(String[] args) {
        SpringApplication.run(JCoverApplication.class, args);
    }
}
