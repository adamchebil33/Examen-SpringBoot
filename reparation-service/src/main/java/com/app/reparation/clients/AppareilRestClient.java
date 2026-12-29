package com.app.reparation.clients;

import com.app.reparation.model.Appareil;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Communication synchrone avec appareil-service.
 * OpenFeign trouve l'adresse du service dans Eureka à partir de son nom.
 * Le JWT de l'utilisateur est transmis dans l'en-tête Authorization, car appareil-service est protégé.
 */
@FeignClient(name = "APPAREIL-SERVICE")
public interface AppareilRestClient {
    @GetMapping("/api/appareil/{id}")
    Appareil getAppareilById(@RequestHeader("Authorization") String token, @PathVariable("id") int id);
}
