package com.coworking.rest.repository;

import com.coworking.rest.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    
    // Richesse métier : Recherche par Email (utile pour l'authentification/identification)
    Optional<Client> findByEmail(String email);
}