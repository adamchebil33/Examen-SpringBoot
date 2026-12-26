package com.app.piece.repository;

import com.app.piece.entities.MouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MouvementStockRepository extends JpaRepository<MouvementStock, Integer> {
    // mouvements d'une pièce, du plus récent au plus ancien
    List<MouvementStock> findAllByPieceIdOrderByIdDesc(int pieceId);
}
