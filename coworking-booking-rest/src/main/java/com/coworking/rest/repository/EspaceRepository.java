package com.coworking.rest.repository;

import com.coworking.rest.model.Espace;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EspaceRepository extends JpaRepository<Espace, Long> {
}