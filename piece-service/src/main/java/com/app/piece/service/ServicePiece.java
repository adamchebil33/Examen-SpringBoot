package com.app.piece.service;

import com.app.piece.entities.MouvementStock;
import com.app.piece.entities.Piece;
import com.app.piece.repository.MouvementStockRepository;
import com.app.piece.repository.PieceRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ServicePiece implements IServicePiece {

    private final PieceRepository pieceRepository;
    private final MouvementStockRepository mouvementStockRepository;

    // retourne null si la référence existe déjà ou si la quantité est négative
    @Override
    @Transactional
    public Piece addPiece(Piece piece) {
        if (piece.getQuantiteStock() < 0 || pieceRepository.findByReference(piece.getReference()).isPresent())
            return null;
        piece.setId(0); // l'id est généré par la BD
        Piece nouvelle = pieceRepository.save(piece);
        if (nouvelle.getQuantiteStock() > 0)
            enregistrerMouvement(nouvelle, "ENTREE", nouvelle.getQuantiteStock());
        return nouvelle;
    }

    @Override
    public List<Piece> getAllPieces() {
        return pieceRepository.findAll();
    }

    @Override
    public Piece getPieceById(int id) {
        return pieceRepository.findById(id).orElse(null);
    }

    // retourne null si la pièce n'existe pas ou si la quantité n'est pas positive
    @Override
    @Transactional
    public Piece ajouterStock(int pieceId, int quantite) {
        Optional<Piece> piece = pieceRepository.findById(pieceId);
        if (piece.isEmpty() || quantite <= 0)
            return null;
        piece.get().setQuantiteStock(piece.get().getQuantiteStock() + quantite);
        enregistrerMouvement(piece.get(), "ENTREE", quantite);
        return pieceRepository.save(piece.get());
    }

    /**
     * Le stock et son historique sont modifiés dans la même transaction :
     * si l'une des deux opérations échoue, l'autre est annulée.
     * Retourne null si la pièce n'existe pas ou si le stock est insuffisant.
     */
    @Override
    @Transactional
    public Piece retirerStock(int pieceId, int quantite) {
        Optional<Piece> piece = pieceRepository.findById(pieceId);
        if (piece.isEmpty() || quantite <= 0 || piece.get().getQuantiteStock() < quantite)
            return null;
        piece.get().setQuantiteStock(piece.get().getQuantiteStock() - quantite);
        enregistrerMouvement(piece.get(), "SORTIE", quantite);
        return pieceRepository.save(piece.get());
    }

    @Override
    public List<MouvementStock> getMouvements(int pieceId) {
        return mouvementStockRepository.findAllByPieceIdOrderByIdDesc(pieceId);
    }

    private void enregistrerMouvement(Piece piece, String type, int quantite) {
        MouvementStock mouvement = new MouvementStock();
        mouvement.setType(type);
        mouvement.setQuantite(quantite);
        mouvement.setDateMouvement(LocalDateTime.now());
        mouvement.setPiece(piece);
        mouvementStockRepository.save(mouvement);
    }
}
