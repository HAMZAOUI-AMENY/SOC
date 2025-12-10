package com.coworking.rest.repository;

import com.coworking.rest.model.Evaluation;
import com.coworking.rest.model.Espace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    List<Evaluation> findByEspace(Espace espace);
    List<Evaluation> findByClientId(Long clientId);
    
    @Query("SELECT AVG(e.note) FROM Evaluation e WHERE e.espace.id = :espaceId")
    Double getNoteMoyenneEspace(@Param("espaceId") Long espaceId);
    
    @Query("SELECT COUNT(e) FROM Evaluation e WHERE e.espace.id = :espaceId")
    Long getNombreEvaluationsEspace(@Param("espaceId") Long espaceId);
}