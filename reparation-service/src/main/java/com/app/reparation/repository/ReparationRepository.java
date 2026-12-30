package com.app.reparation.repository;

import com.app.reparation.entities.Reparation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReparationRepository extends JpaRepository<Reparation, Integer> {
    // historique des réparations d'un appareil
    List<Reparation> findAllByAppareilId(int appareilId);

    // réparations de plusieurs appareils, de la plus récente à la plus ancienne
    List<Reparation> findAllByAppareilIdInOrderByIdDesc(List<Integer> appareilIds);
}
