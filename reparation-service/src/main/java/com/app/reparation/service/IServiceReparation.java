package com.app.reparation.service;

import com.app.reparation.entities.LignePiece;
import com.app.reparation.entities.Reparation;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IServiceReparation {
    Reparation addReparation(Reparation reparation);
    Page<Reparation> getAllReparations(int page, int size);
    Reparation getReparationById(int id);
    List<Reparation> getReparationsByAppareil(int appareilId);
    LignePiece addPieceToReparation(int reparationId, int pieceId, int quantite);
    List<LignePiece> getLignes(int reparationId);
    Reparation terminerReparation(int reparationId, double mainOeuvre);
}
