package com.app.reparation.clients;

import com.app.reparation.model.Piece;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Communication synchrone avec piece-service, en transmettant le JWT de l'utilisateur.
 */
@FeignClient(name = "PIECE-SERVICE")
public interface PieceRestClient {
    @PostMapping("/api/piece/retirerstock")
    Piece retirerStock(@RequestHeader("Authorization") String token,
                       @RequestParam("pieceId") int pieceId, @RequestParam("quantite") int quantite);
}
