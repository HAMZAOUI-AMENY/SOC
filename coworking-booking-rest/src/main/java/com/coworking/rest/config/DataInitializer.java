package com.coworking.rest.config;

import com.coworking.rest.model.Client;
import com.coworking.rest.model.Espace;
import com.coworking.rest.model.Reservation;
import com.coworking.rest.repository.ClientRepository;
import com.coworking.rest.repository.EspaceRepository;
import com.coworking.rest.repository.ReservationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;

@Component // Indique à Spring de gérer et d'exécuter ce composant au démarrage
public class DataInitializer implements CommandLineRunner {

    @Autowired private EspaceRepository espaceRepository;
    @Autowired private ClientRepository clientRepository;
    @Autowired private ReservationRepository reservationRepository;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n--- Initialisation des données H2 pour le service REST :8082 ---");

        // 1. Initialisation des ESPACES
        // Les ID seront générés : Espace 1, Espace 2, Espace 3
        Espace espace1 = new Espace(null, "Bureau Privé Calme", "BUREAU_PRIVE", 4, 30.0);
        Espace espace2 = new Espace(null, "Grande Salle de Projet", "SALLE_REUNION", 15, 75.0);
        Espace espace3 = new Espace(null, "Poste Open Space Express", "OPEN_SPACE", 1, 10.0);
        
        // Il est crucial de sauvegarder et récupérer les IDs pour les réservations
        espace1 = espaceRepository.save(espace1); 
        espace2 = espaceRepository.save(espace2);
        espaceRepository.save(espace3);

        System.out.println("-> 3 Espaces créés (IDs : 1, 2, 3)");

        // 2. Initialisation des CLIENTS
        // idAbonnementSoap simule l'ID du plan récupéré via le service SOAP
        Client client1 = new Client(null, "Dupont", "Alice", "alice@test.com", "0611223344", 1L); 
        Client client2 = new Client(null, "Martin", "Julien", "julien@test.com", "0755667788", 2L);
        
        client1 = clientRepository.save(client1);
        clientRepository.save(client2);
        
        System.out.println("-> 2 Clients créés (IDs : 1, 2)");

        // 3. Initialisation des RÉSERVATIONS
        // Simuler une réservation de l'Espace 1 par le Client 1
        LocalDateTime debut = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime fin = debut.plusHours(4); // Durée de 4 heures
        
        double montant = 4 * espace1.getPrixHeure(); // 4 heures * 30.0 = 120.0
        
        Reservation reservation1 = new Reservation(
            null, 
            client1.getId(), 
            debut, 
            fin, 
            montant, 
            espace1 // Liaison ManyToOne avec l'Espace
        );
        reservationRepository.save(reservation1);
        
        System.out.println("-> 1 Réservation initiale créée (Espace 1, Client 1, Montant 120.0)");
        System.out.println("--- Service REST prêt pour les tests Postman sur le port 8082 ---");
    }
}