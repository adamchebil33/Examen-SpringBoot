# Atelier de réparation

Mini-projet Spring Boot (5ème GL) : gestion d'un atelier de réparation d'appareils, selon une architecture microservices.

## Services techniques

| Service | Port | Rôle |
|---|---|---|
| config-service | 9999 | Centralise la configuration des microservices |
| discovery-service | 8761 | Annuaire des microservices (Eureka) |
| gateway-service | 8888 | Point d'entrée unique, routage dynamique |

## Services fonctionnels

| Service | Port | BD | Rôle |
|---|---|---|---|
| appareil-service | 8081 | bd-appareil | Clients, appareils déposés et leurs accessoires |
| piece-service | 8082 | bd-piece | Pièces de rechange et mouvements de stock |
| reparation-service | 8083 | bd-reparation | Réparations et pièces utilisées |

`reparation-service` communique avec `appareil-service` et `piece-service` de façon synchrone avec OpenFeign : il vérifie que l'appareil existe et retire du stock les pièces utilisées.

## Démarrage

Technologies : Java 17+, Spring Boot 4.2.0, Spring Cloud 2026.0.0.

Démarrer les services dans cet ordre, chacun dans son dossier, avec `./mvnw spring-boot:run` :

1. config-service
2. discovery-service
3. gateway-service
4. appareil-service, piece-service et reparation-service (MySQL doit être démarré)

Dans IntelliJ IDEA : ouvrir le dossier racine, chaque service est chargé comme un module Maven.

Les identifiants MySQL par défaut sont `root` sans mot de passe. Pour les changer, définir les variables d'environnement `DB_USERNAME` et `DB_PASSWORD`.

- Interface d'Eureka : http://localhost:8761
- Swagger de appareil-service : http://localhost:8081/swagger-ui.html
- Swagger de piece-service : http://localhost:8082/swagger-ui.html
- Swagger de reparation-service : http://localhost:8083/swagger-ui.html
