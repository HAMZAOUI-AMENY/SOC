package com.coworking.grpc;

import org.springframework.boot.ApplicationRunner; // Utilisation de ApplicationRunner
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CoworkingGrpcApplication {

    public static void main(String[] args) {
        // La méthode run() démarre le serveur et ne retourne pas.
        SpringApplication.run(CoworkingGrpcApplication.class, args);
    }

    /**
     * Correction fiable : Définit un bean ApplicationRunner pour exécuter le code
     * une fois que Spring Boot a terminé son démarrage.
     */
    @Bean
    public ApplicationRunner initializationMessageRunner() {
        return args -> {
            // Ce code est exécuté après le log "Started Application..."
            System.out.println("===========================================");
            System.out.println("✅ Service gRPC démarré avec succès !");
            System.out.println("📡 Port gRPC: 9090");
            System.out.println("🌐 Port HTTP: 8084");
            System.out.println("💾 Console H2: http://localhost:8084/h2-console");
            System.out.println("===========================================");
        };
    }
}