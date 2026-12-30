package com.app.appareil.repository;

import com.app.appareil.entities.Appareil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AppareilRepository extends JpaRepository<Appareil, Integer> {

    Optional<Appareil> findByNumeroSerie(String numeroSerie);

    // solution au problème N+1 avec EntityGraph : le client est chargé dans la même requête
    @Override
    @EntityGraph(attributePaths = {"client"})
    Page<Appareil> findAll(Pageable pageable);

    // solution au problème N+1 avec JOIN FETCH.
    // LEFT permet de garder aussi les appareils déposés sans accessoire
    @Query("select a from Appareil a join fetch a.client left join fetch a.accessoires where a.client.id = :clientId")
    List<Appareil> findAllByClient(int clientId);

    // appareils du client connecté (par son email)
    @EntityGraph(attributePaths = {"client"})
    List<Appareil> findAllByClientEmail(String email);

    // appareils déposés avec un accessoire donné (par son nom)
    @EntityGraph(attributePaths = {"client"})
    List<Appareil> findAllByAccessoiresNom(String nom);
}
