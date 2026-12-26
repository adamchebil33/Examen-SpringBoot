package com.app.reparation.repository;

import com.app.reparation.entities.LignePiece;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LignePieceRepository extends JpaRepository<LignePiece, Integer> {
    // pièces utilisées dans une réparation
    List<LignePiece> findAllByReparationId(int reparationId);
}
