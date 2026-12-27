package com.app.reparation.clients;

import com.app.reparation.model.Appareil;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Communication synchrone avec appareil-service.
 * OpenFeign trouve l'adresse du service dans Eureka à partir de son nom.
 */
@FeignClient(name = "APPAREIL-SERVICE")
public interface AppareilRestClient {
    @GetMapping("/api/appareil/{id}")
    Appareil getAppareilById(@PathVariable("id") int id);
}
