package com.app.reparation.controller;

import com.app.reparation.entities.LignePiece;
import com.app.reparation.entities.Reparation;
import com.app.reparation.service.IServiceReparation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Le JWT est lu dans l'en-tête Authorization pour être transmis aux autres microservices.
 * Il est noté non obligatoire car Swagger l'ajoute lui-même avec le bouton Authorize ;
 * une requête sans JWT est déjà refusée (401) par SecurityConfig.
 */
@RestController
@RequestMapping("/api/reparation/")
@AllArgsConstructor
public class ReparationRestController {

    private final IServiceReparation iServiceReparation;

    // liste paginée : la première page porte le numéro 0
    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public Page<Reparation> all(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "5") int size,
                                @RequestHeader(name = "Authorization", required = false) String token) {
        return iServiceReparation.getAllReparations(page, size, token);
    }

    @PostMapping("add")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Réparation ajoutée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Reparation.class))),
            @ApiResponse(responseCode = "409", description = "Appareil inexistant",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> add(@RequestBody Reparation reparation,
                                 @RequestHeader(name = "Authorization", required = false) String token) {
        Reparation r = iServiceReparation.addReparation(reparation, token);
        if (r != null)
            return new ResponseEntity<>(r, HttpStatus.CREATED);
        else
            return new ResponseEntity<>("Appareil inexistant", HttpStatus.CONFLICT);
    }

    @GetMapping("{id}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Réparation trouvée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Reparation.class))),
            @ApiResponse(responseCode = "404", description = "Réparation introuvable",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> getById(@PathVariable int id, @RequestHeader(name = "Authorization", required = false) String token) {
        Reparation r = iServiceReparation.getReparationById(id, token);
        if (r != null)
            return new ResponseEntity<>(r, HttpStatus.OK);
        else
            return new ResponseEntity<>("Réparation introuvable", HttpStatus.NOT_FOUND);
    }

    // réparations du client connecté
    @GetMapping("mesreparations")
    public List<Reparation> getMesReparations(@RequestHeader(name = "Authorization", required = false) String token) {
        return iServiceReparation.getMesReparations(token);
    }

    @GetMapping("mesreparations/{id}/lignes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pièces utilisées",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = LignePiece.class))),
            @ApiResponse(responseCode = "404", description = "Réparation introuvable",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> getMesLignes(@PathVariable int id,
                                          @RequestHeader(name = "Authorization", required = false) String token) {
        List<LignePiece> lignes = iServiceReparation.getMesLignes(id, token);
        if (lignes != null)
            return new ResponseEntity<>(lignes, HttpStatus.OK);
        else
            return new ResponseEntity<>("Réparation introuvable", HttpStatus.NOT_FOUND);
    }

    // historique des réparations d'un appareil
    @GetMapping("appareil/{appareilId}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public List<Reparation> getByAppareil(@PathVariable int appareilId) {
        return iServiceReparation.getReparationsByAppareil(appareilId);
    }

    @PostMapping("addpiece")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pièce ajoutée et stock diminué",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = LignePiece.class))),
            @ApiResponse(responseCode = "409", description = "Pièce non ajoutée",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> addPiece(@RequestParam int reparationId, @RequestParam int pieceId,
                                      @RequestParam int quantite,
                                      @RequestHeader(name = "Authorization", required = false) String token) {
        LignePiece ligne = iServiceReparation.addPieceToReparation(reparationId, pieceId, quantite, token);
        if (ligne != null)
            return new ResponseEntity<>(ligne, HttpStatus.OK);
        else
            return new ResponseEntity<>("Réparation inexistante ou terminée, pièce inexistante ou stock insuffisant",
                    HttpStatus.CONFLICT);
    }

    @GetMapping("{id}/lignes")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public List<LignePiece> getLignes(@PathVariable int id) {
        return iServiceReparation.getLignes(id);
    }

    @PostMapping("terminer")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Réparation terminée et coût calculé",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Reparation.class))),
            @ApiResponse(responseCode = "409", description = "Réparation non terminée",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> terminer(@RequestParam int reparationId, @RequestParam double mainOeuvre,
                                      @RequestHeader(name = "Authorization", required = false) String token) {
        Reparation r = iServiceReparation.terminerReparation(reparationId, mainOeuvre, token);
        if (r != null)
            return new ResponseEntity<>(r, HttpStatus.OK);
        else
            return new ResponseEntity<>("Réparation inexistante ou déjà terminée, ou main d'oeuvre négative", HttpStatus.CONFLICT);
    }
}
