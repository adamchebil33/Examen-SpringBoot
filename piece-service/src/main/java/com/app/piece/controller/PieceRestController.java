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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/piece/")
@AllArgsConstructor
public class PieceRestController {

    private final IServicePiece iServicePiece;

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public List<Piece> all() {
        return iServicePiece.getAllPieces();
    }

    @PostMapping("add")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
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
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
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
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> ajouterStock(@RequestParam int pieceId, @RequestParam int quantite) {
        Piece p = iServicePiece.ajouterStock(pieceId, quantite);
        if (p != null)
            return new ResponseEntity<>(p, HttpStatus.OK);
        else
            return new ResponseEntity<>("Pièce inexistante ou quantité invalide", HttpStatus.CONFLICT);
    }

    // cette action est aussi appelée par reparation-service
    // (réponse vide si la pièce n'existe pas, si la quantité est invalide ou si le stock est insuffisant)
    @PostMapping("retirerstock")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public Piece retirerStock(@RequestParam int pieceId, @RequestParam int quantite) {
        return iServicePiece.retirerStock(pieceId, quantite);
    }

    @GetMapping("{id}/mouvements")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public List<MouvementStock> getMouvements(@PathVariable int id) {
        return iServicePiece.getMouvements(id);
    }
}
