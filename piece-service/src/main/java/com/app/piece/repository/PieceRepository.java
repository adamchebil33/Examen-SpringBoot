package com.app.piece.repository;

import com.app.piece.entities.Piece;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PieceRepository extends JpaRepository<Piece, Integer> {
    Optional<Piece> findByReference(String reference);
}
