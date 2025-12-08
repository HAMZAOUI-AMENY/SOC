package com.coworking.orchestrator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 👇 AJOUTEZ (scanBasePackages = "com.coworking")
@SpringBootApplication(scanBasePackages = "com.coworking") 
public class OrchestratorServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrchestratorServiceApplication.class, args);
    }
}