package com.app.appareil.repository;

import com.app.appareil.entities.Accessoire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccessoireRepository extends JpaRepository<Accessoire, Integer> {
    Optional<Accessoire> findByNom(String nom);
}
