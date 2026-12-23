# Atelier de réparation

Mini-projet Spring Boot (5ème GL) : gestion d'un atelier de réparation d'appareils, selon une architecture microservices.

## Services techniques

| Service | Port | Rôle |
|---|---|---|
| config-service | 9999 | Centralise la configuration des microservices |
| discovery-service | 8761 | Annuaire des microservices (Eureka) |
| gateway-service | 8888 | Point d'entrée unique, routage dynamique |

## Démarrage

Technologies : Java 17+, Spring Boot 4.2.0, Spring Cloud 2026.0.0.

Démarrer les services dans cet ordre, chacun dans son dossier, avec `./mvnw spring-boot:run` :

1. config-service
2. discovery-service
3. gateway-service

Interface d'Eureka : http://localhost:8761
