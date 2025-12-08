package com.coworking.rest.repository;

import com.coworking.rest.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Import nécessaire
import org.springframework.data.repository.query.Param; // Import nécessaire
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    // Richesse fonctionnelle : Recherche des réservations qui chevauchent l'intervalle donné
    @Query("SELECT r FROM Reservation r WHERE r.fin > :startTime AND r.debut < :endTime")
    List<Reservation> findOverlappingReservations(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    List<Reservation> findByDebutBetween(LocalDateTime start, LocalDateTime end);
}