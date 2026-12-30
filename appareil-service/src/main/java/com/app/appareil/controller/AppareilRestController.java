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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appareil/")
@AllArgsConstructor
public class AppareilRestController {

    private final IServiceAppareil iServiceAppareil;

    // liste paginée : la première page porte le numéro 0
    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public Page<AppareilDTO> all(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "5") int size) {
        return iServiceAppareil.getAllAppareils(page, size);
    }

    @PostMapping("add")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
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

    // cette action est aussi appelée par reparation-service (réponse vide si l'appareil n'existe pas)
    @GetMapping("{id}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public AppareilDTO getById(@PathVariable int id) {
        return iServiceAppareil.getAppareilById(id);
    }

    @PostMapping("addaccessoire")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> addAccessoire(@RequestParam int appareilId, @RequestParam int accessoireId) {
        AppareilDTO a = iServiceAppareil.addAccessoireToAppareil(appareilId, accessoireId);
        if (a != null)
            return new ResponseEntity<>(a, HttpStatus.OK);
        else
            return new ResponseEntity<>("Appareil ou accessoire inexistant, ou accessoire déjà associé", HttpStatus.CONFLICT);
    }

    // appareils du client connecté : l'email est lu dans le JWT, il ne peut donc pas être choisi par l'utilisateur.
    // cette action est aussi appelée par reparation-service
    @GetMapping("mesappareils")
    public List<AppareilDTO> getMesAppareils(Authentication authentication) {
        String email = ((Jwt) authentication.getPrincipal()).getClaimAsString("email");
        return iServiceAppareil.getAppareilsByEmailClient(email);
    }

    @GetMapping("client/{clientId}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public List<AppareilDTO> getByClient(@PathVariable int clientId) {
        return iServiceAppareil.getAppareilsByClient(clientId);
    }

    @GetMapping("accessoire")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> getByAccessoire(@RequestParam String nom) {
        List<AppareilDTO> appareils = iServiceAppareil.getAppareilsByAccessoire(nom);
        if (appareils != null)
            return new ResponseEntity<>(appareils, HttpStatus.OK);
        else
            return new ResponseEntity<>("Accessoire introuvable", HttpStatus.NOT_FOUND);
    }
}
