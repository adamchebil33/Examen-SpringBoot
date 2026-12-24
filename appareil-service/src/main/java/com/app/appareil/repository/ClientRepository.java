package com.app.appareil.repository;

import com.app.appareil.entities.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Integer> {
    // requête dérivée : select ... where tel = ?
    Optional<Client> findByTel(String tel);
}
