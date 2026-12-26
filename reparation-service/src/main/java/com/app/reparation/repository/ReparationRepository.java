package com.app.reparation.repository;

import com.app.reparation.entities.Reparation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReparationRepository extends JpaRepository<Reparation, Integer> {
    // historique des réparations d'un appareil
    List<Reparation> findAllByAppareilId(int appareilId);
}
