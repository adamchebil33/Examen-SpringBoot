package com.app.piece.controller;

import com.app.piece.entities.MouvementStock;
import com.app.piece.entities.Piece;
import com.app.piece.service.IServicePiece;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/piece/")
@AllArgsConstructor
public class PieceRestController {

    private final IServicePiece iServicePiece;

    @GetMapping
    public List<Piece> all() {
        return iServicePiece.getAllPieces();
    }

    @PostMapping("add")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Pièce ajoutée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Piece.class))),
            @ApiResponse(responseCode = "409", description = "Pièce non ajoutée",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> add(@RequestBody Piece piece) {
        Piece p = iServicePiece.addPiece(piece);
        if (p != null)
            return new ResponseEntity<>(p, HttpStatus.CREATED);
        else
            return new ResponseEntity<>("Référence déjà utilisée ou quantité négative", HttpStatus.CONFLICT);
    }

    @GetMapping("{id}")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pièce trouvée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Piece.class))),
            @ApiResponse(responseCode = "404", description = "Pièce introuvable",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> getById(@PathVariable int id) {
        Piece p = iServicePiece.getPieceById(id);
        if (p != null)
            return new ResponseEntity<>(p, HttpStatus.OK);
        else
            return new ResponseEntity<>("Pièce introuvable", HttpStatus.NOT_FOUND);
    }

    @PostMapping("ajouterstock")
    public ResponseEntity<?> ajouterStock(@RequestParam int pieceId, @RequestParam int quantite) {
        Piece p = iServicePiece.ajouterStock(pieceId, quantite);
        if (p != null)
            return new ResponseEntity<>(p, HttpStatus.OK);
        else
            return new ResponseEntity<>("Pièce inexistante ou quantité invalide", HttpStatus.CONFLICT);
    }

    // cette action sera aussi appelée par reparation-service
    @PostMapping("retirerstock")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stock diminué",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Piece.class))),
            @ApiResponse(responseCode = "409", description = "Pièce inexistante ou stock insuffisant",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> retirerStock(@RequestParam int pieceId, @RequestParam int quantite) {
        Piece p = iServicePiece.retirerStock(pieceId, quantite);
        if (p != null)
            return new ResponseEntity<>(p, HttpStatus.OK);
        else
            return new ResponseEntity<>("Pièce inexistante, quantité invalide ou stock insuffisant", HttpStatus.CONFLICT);
    }

    @GetMapping("{id}/mouvements")
    public List<MouvementStock> getMouvements(@PathVariable int id) {
        return iServicePiece.getMouvements(id);
    }
}
