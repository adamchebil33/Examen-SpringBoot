package com.app.notification.controller;

import com.app.notification.entities.Notification;
import com.app.notification.service.IServiceNotification;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Consultation des notifications. Il n'y a pas d'action d'ajout :
 * une notification est créée seulement à la réception d'un message RabbitMQ.
 */
@RestController
@RequestMapping("/api/notification/")
@AllArgsConstructor
public class NotificationRestController {

    private final IServiceNotification iServiceNotification;

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public List<Notification> all() {
        return iServiceNotification.getAllNotifications();
    }

    @GetMapping("client/{clientId}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public List<Notification> getByClient(@PathVariable int clientId) {
        return iServiceNotification.getNotificationsByClient(clientId);
    }

    @PostMapping("marquerlue")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification marquée comme lue",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Notification.class))),
            @ApiResponse(responseCode = "404", description = "Notification introuvable",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> marquerLue(@RequestParam int id) {
        Notification n = iServiceNotification.marquerLue(id);
        if (n != null)
            return new ResponseEntity<>(n, HttpStatus.OK);
        else
            return new ResponseEntity<>("Notification introuvable", HttpStatus.NOT_FOUND);
    }

    // notifications du client connecté : l'email est lu dans le JWT
    @GetMapping("mesnotifications")
    public List<Notification> getMesNotifications(Authentication authentication) {
        String email = ((Jwt) authentication.getPrincipal()).getClaimAsString("email");
        return iServiceNotification.getNotificationsByEmailClient(email);
    }

    @PostMapping("mesnotifications/marquerlue")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification marquée comme lue",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Notification.class))),
            @ApiResponse(responseCode = "404", description = "Notification introuvable",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> marquerMaNotificationLue(@RequestParam int id, Authentication authentication) {
        String email = ((Jwt) authentication.getPrincipal()).getClaimAsString("email");
        Notification n = iServiceNotification.marquerMaNotificationLue(id, email);
        if (n != null)
            return new ResponseEntity<>(n, HttpStatus.OK);
        else
            return new ResponseEntity<>("Notification introuvable", HttpStatus.NOT_FOUND);
    }
}
