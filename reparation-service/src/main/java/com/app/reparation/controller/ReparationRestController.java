package com.app.reparation.controller;

import com.app.reparation.entities.LignePiece;
import com.app.reparation.entities.Reparation;
import com.app.reparation.service.IServiceReparation;
import feign.FeignException;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reparation/")
@AllArgsConstructor
public class ReparationRestController {

    private final IServiceReparation iServiceReparation;

    // liste paginée : la première page porte le numéro 0
    @GetMapping
    public Page<Reparation> all(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "5") int size) {
        return iServiceReparation.getAllReparations(page, size);
    }

    @PostMapping("add")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Réparation ajoutée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Reparation.class))),
            @ApiResponse(responseCode = "409", description = "Appareil inexistant",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string"))),
            @ApiResponse(responseCode = "503", description = "appareil-service indisponible",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> add(@RequestBody Reparation reparation) {
        try {
            Reparation r = iServiceReparation.addReparation(reparation);
            if (r != null)
                return new ResponseEntity<>(r, HttpStatus.CREATED);
            else
                return new ResponseEntity<>("Appareil inexistant", HttpStatus.CONFLICT);
        } catch (FeignException e) {
            return new ResponseEntity<>("Le service des appareils est indisponible", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    @GetMapping("{id}")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Réparation trouvée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Reparation.class))),
            @ApiResponse(responseCode = "404", description = "Réparation introuvable",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> getById(@PathVariable int id) {
        Reparation r = iServiceReparation.getReparationById(id);
        if (r != null)
            return new ResponseEntity<>(r, HttpStatus.OK);
        else
            return new ResponseEntity<>("Réparation introuvable", HttpStatus.NOT_FOUND);
    }

    // historique des réparations d'un appareil
    @GetMapping("appareil/{appareilId}")
    public List<Reparation> getByAppareil(@PathVariable int appareilId) {
        return iServiceReparation.getReparationsByAppareil(appareilId);
    }

    @PostMapping("addpiece")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pièce ajoutée et stock diminué",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = LignePiece.class))),
            @ApiResponse(responseCode = "409", description = "Pièce non ajoutée",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string"))),
            @ApiResponse(responseCode = "503", description = "piece-service indisponible",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> addPiece(@RequestParam int reparationId, @RequestParam int pieceId,
                                      @RequestParam int quantite) {
        try {
            LignePiece ligne = iServiceReparation.addPieceToReparation(reparationId, pieceId, quantite);
            if (ligne != null)
                return new ResponseEntity<>(ligne, HttpStatus.OK);
            else
                return new ResponseEntity<>("Réparation inexistante ou terminée, pièce inexistante ou stock insuffisant",
                        HttpStatus.CONFLICT);
        } catch (FeignException e) {
            return new ResponseEntity<>("Le service des pièces est indisponible", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    @GetMapping("{id}/lignes")
    public List<LignePiece> getLignes(@PathVariable int id) {
        return iServiceReparation.getLignes(id);
    }

    @PostMapping("terminer")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Réparation terminée et coût calculé",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Reparation.class))),
            @ApiResponse(responseCode = "409", description = "Réparation non terminée",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string"))),
            @ApiResponse(responseCode = "503", description = "appareil-service ou RabbitMQ indisponible",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> terminer(@RequestParam int reparationId, @RequestParam double mainOeuvre) {
        try {
            Reparation r = iServiceReparation.terminerReparation(reparationId, mainOeuvre);
            if (r != null)
                return new ResponseEntity<>(r, HttpStatus.OK);
            else
                return new ResponseEntity<>("Réparation inexistante ou déjà terminée, ou main d'oeuvre négative",
                        HttpStatus.CONFLICT);
        } catch (FeignException e) {
            return new ResponseEntity<>("Le service des appareils est indisponible", HttpStatus.SERVICE_UNAVAILABLE);
        } catch (AmqpException e) {
            return new ResponseEntity<>("RabbitMQ est indisponible, la réparation reste en cours", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}
