package com.coworking.rest.repository;

import com.coworking.rest.model.EspaceEquipement;
import com.coworking.rest.model.Espace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface EspaceEquipementRepository extends JpaRepository<EspaceEquipement, Long> {
    List<EspaceEquipement> findByEspace(Espace espace);
    
    @Query("SELECT ee.espace FROM EspaceEquipement ee WHERE ee.equipement.id = :equipementId")
    List<Espace> findEspacesByEquipement(@Param("equipementId") Long equipementId);
}