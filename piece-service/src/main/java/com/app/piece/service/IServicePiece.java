package com.app.piece.service;

import com.app.piece.entities.MouvementStock;
import com.app.piece.entities.Piece;

import java.util.List;

public interface IServicePiece {
    Piece addPiece(Piece piece);
    List<Piece> getAllPieces();
    Piece getPieceById(int id);
    Piece ajouterStock(int pieceId, int quantite);
    Piece retirerStock(int pieceId, int quantite);
    List<MouvementStock> getMouvements(int pieceId);
}
