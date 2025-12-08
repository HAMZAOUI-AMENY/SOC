package com.coworking.rest.controller;

import com.coworking.rest.model.Espace; // Nécessaire pour la relation
import com.coworking.rest.model.Reservation;
import com.coworking.rest.repository.EspaceRepository;
import com.coworking.rest.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/reservations") // Endpoint dédié aux Réservations
public class ReservationController { // Le nouveau nom est plus clair

    @Autowired
    private EspaceRepository espaceRepository; // Toujours nécessaire pour récupérer le prix
    
    @Autowired
    private ReservationRepository reservationRepository;

    // POST: Créer une réservation (Logique Richesse)
    // URL: POST http://localhost:8082/api/v1/reservations/reserver/1
    @PostMapping("/reserver/{espaceId}")
    public ResponseEntity<Reservation> reserverEspace(
        @PathVariable Long espaceId, 
        @RequestBody Reservation reservationDetails) 
    {
        Optional<Espace> espaceOpt = espaceRepository.findById(espaceId);
        if (espaceOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        Espace espace = espaceOpt.get();

        // Logique de calcul du montant
        long heures = Duration.between(reservationDetails.getDebut(), reservationDetails.getFin()).toHours();
        double montant = heures * espace.getPrixHeure();
        
        reservationDetails.setMontantTotal(montant);
        reservationDetails.setEspace(espace);
        
        Reservation nouvelleReservation = reservationRepository.save(reservationDetails);
        return new ResponseEntity<>(nouvelleReservation, HttpStatus.CREATED);
    }
    
    // GET: Lire toutes les réservations (R de CRUD - All)
    @GetMapping
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    // GET: Consultation des réservations pour une période (Richesse)
    // URL: GET http://localhost:8082/api/v1/reservations?start=...&end=...
    @GetMapping("/period")
    public List<Reservation> getReservationsByPeriod(
        @RequestParam LocalDateTime start,
        @RequestParam LocalDateTime end) 
    {
        return reservationRepository.findByDebutBetween(start, end);
    }

    // PUT: Mettre à jour une Réservation (U de CRUD)
    @PutMapping("/{id}")
    public ResponseEntity<Reservation> updateReservation(@PathVariable Long id, @RequestBody Reservation detailsReservation) {
        // Logique complète de mise à jour (incluant le recalcul du montant)
        return reservationRepository.findById(id)
            .map(reservation -> {
                reservation.setDebut(detailsReservation.getDebut());
                reservation.setFin(detailsReservation.getFin());
                
                // Recalculer le montant total en utilisant l'espace original
                long heures = Duration.between(reservation.getDebut(), reservation.getFin()).toHours();
                double montant = heures * reservation.getEspace().getPrixHeure();
                reservation.setMontantTotal(montant);

                Reservation updatedReservation = reservationRepository.save(reservation);
                return ResponseEntity.ok(updatedReservation);
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE: Supprimer une Réservation (D de CRUD)
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteReservation(@PathVariable Long id) {
        try {
            reservationRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}