package com.app.appareil.controller;

import com.app.appareil.entities.Client;
import com.app.appareil.service.IServiceClient;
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
@RequestMapping("/api/client/")
@AllArgsConstructor
public class ClientRestController {

    private final IServiceClient iServiceClient;

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public List<Client> all() {
        return iServiceClient.getAllClients();
    }

    @PostMapping("add")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Client ajouté",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Client.class))),
            @ApiResponse(responseCode = "409", description = "Client non ajouté",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> add(@RequestBody Client client) {
        Client c = iServiceClient.addClient(client);
        if (c != null)
            return new ResponseEntity<>(c, HttpStatus.CREATED);
        else
            return new ResponseEntity<>("Ce numéro de téléphone est déjà utilisé", HttpStatus.CONFLICT);
    }

    @GetMapping("{id}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Client trouvé",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Client.class))),
            @ApiResponse(responseCode = "404", description = "Client introuvable",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> getById(@PathVariable int id) {
        Client c = iServiceClient.getClientById(id);
        if (c != null)
            return new ResponseEntity<>(c, HttpStatus.OK);
        else
            return new ResponseEntity<>("Client introuvable", HttpStatus.NOT_FOUND);
    }

    @GetMapping("find")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Client trouvé",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Client.class))),
            @ApiResponse(responseCode = "404", description = "Aucun client avec ce numéro",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> getByTel(@RequestParam String tel) {
        Client c = iServiceClient.getClientByTel(tel);
        if (c != null)
            return new ResponseEntity<>(c, HttpStatus.OK);
        else
            return new ResponseEntity<>("Aucun client avec ce numéro", HttpStatus.NOT_FOUND);
    }
}
