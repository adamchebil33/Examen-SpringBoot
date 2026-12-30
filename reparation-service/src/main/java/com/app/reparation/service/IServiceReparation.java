package com.app.reparation.service;

import com.app.reparation.entities.LignePiece;
import com.app.reparation.entities.Reparation;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IServiceReparation {
    Reparation addReparation(Reparation reparation, String token);
    Page<Reparation> getAllReparations(int page, int size, String token);
    Reparation getReparationById(int id, String token);
    List<Reparation> getReparationsByAppareil(int appareilId);
    LignePiece addPieceToReparation(int reparationId, int pieceId, int quantite, String token);
    List<LignePiece> getLignes(int reparationId);
    Reparation terminerReparation(int reparationId, double mainOeuvre, String token);
    List<Reparation> getMesReparations(String token);
    List<LignePiece> getMesLignes(int reparationId, String token);
}
