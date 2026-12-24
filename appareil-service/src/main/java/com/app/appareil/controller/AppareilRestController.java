package com.app.appareil.controller;

import com.app.appareil.dto.AppareilDTO;
import com.app.appareil.service.IServiceAppareil;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appareil/")
@AllArgsConstructor
public class AppareilRestController {

    private final IServiceAppareil iServiceAppareil;

    // liste paginée : la première page porte le numéro 0
    @GetMapping
    public Page<AppareilDTO> all(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "5") int size) {
        return iServiceAppareil.getAllAppareils(page, size);
    }

    @PostMapping("add")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Appareil ajouté",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AppareilDTO.class))),
            @ApiResponse(responseCode = "409", description = "Appareil non ajouté",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> add(@RequestBody AppareilDTO dto) {
        AppareilDTO a = iServiceAppareil.addAppareil(dto);
        if (a != null)
            return new ResponseEntity<>(a, HttpStatus.CREATED);
        else
            return new ResponseEntity<>("Client inexistant ou numéro de série déjà enregistré", HttpStatus.CONFLICT);
    }

    // cette action sera aussi appelée par reparation-service
    @GetMapping("{id}")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Appareil trouvé",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AppareilDTO.class))),
            @ApiResponse(responseCode = "404", description = "Appareil introuvable",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> getById(@PathVariable int id) {
        AppareilDTO a = iServiceAppareil.getAppareilById(id);
        if (a != null)
            return new ResponseEntity<>(a, HttpStatus.OK);
        else
            return new ResponseEntity<>("Appareil introuvable", HttpStatus.NOT_FOUND);
    }

    @PostMapping("addaccessoire")
    public ResponseEntity<?> addAccessoire(@RequestParam int appareilId, @RequestParam int accessoireId) {
        AppareilDTO a = iServiceAppareil.addAccessoireToAppareil(appareilId, accessoireId);
        if (a != null)
            return new ResponseEntity<>(a, HttpStatus.OK);
        else
            return new ResponseEntity<>("Appareil ou accessoire inexistant, ou accessoire déjà associé", HttpStatus.CONFLICT);
    }

    @GetMapping("client/{clientId}")
    public List<AppareilDTO> getByClient(@PathVariable int clientId) {
        return iServiceAppareil.getAppareilsByClient(clientId);
    }

    @GetMapping("accessoire")
    public ResponseEntity<?> getByAccessoire(@RequestParam String nom) {
        List<AppareilDTO> appareils = iServiceAppareil.getAppareilsByAccessoire(nom);
        if (appareils != null)
            return new ResponseEntity<>(appareils, HttpStatus.OK);
        else
            return new ResponseEntity<>("Accessoire introuvable", HttpStatus.NOT_FOUND);
    }
}
