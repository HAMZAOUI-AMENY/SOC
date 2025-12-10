package com.coworking.rest.repository;

import com.coworking.rest.model.Equipement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EquipementRepository extends JpaRepository<Equipement, Long> {
    List<Equipement> findByDisponible(boolean disponible);
    List<Equipement> findByType(String type);
}