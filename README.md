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
| notification-service | 8084 | bd-notification | Notifications envoyées aux clients |
| security-service | 8085 | bd-security | Utilisateurs, rôles et génération des JWT |

`reparation-service` communique avec `appareil-service` et `piece-service` de façon synchrone avec OpenFeign : il vérifie que l'appareil existe et retire du stock les pièces utilisées.

Quand une réparation est terminée, `reparation-service` envoie un message à `notification-service` de façon asynchrone avec RabbitMQ. Le message reste dans la file d'attente si `notification-service` est arrêté.

## Interface web

L'interface (HTML, CSS et JavaScript, sans framework) se trouve dans `gateway-service/src/main/resources/static`. Elle est servie par la gateway, qui reste le seul point d'entrée : aucune installation supplémentaire n'est nécessaire.

## Sécurité

`security-service` gère l'inscription (`/registration/appuser`) et la connexion (`/auth/login`), qui retourne un JWT signé avec HS512 et valable 60 minutes. Un nouvel inscrit reçoit le rôle USER.

Les autres services vérifient ce JWT, à envoyer dans l'en-tête `Authorization: Bearer <token>` : ADMIN (l'atelier) gère toutes les données, USER (un client) voit seulement ses propres appareils, réparations et notifications. Le client est reconnu par l'email de son compte, placé dans le JWT : il doit être le même que celui enregistré par l'atelier. `reparation-service` transmet le JWT reçu à `appareil-service` et `piece-service`.

La clé secrète n'est pas dans le code : elle est fournie à config-service par la variable d'environnement `JWT_SECRET` (64 caractères), puis config-service la transmet aux autres services. Pour en générer une : `openssl rand -hex 32`.

Comptes de démonstration (données fictives, à utiliser seulement en local) : `admin` / `admin123` (rôles ADMIN et USER) et `user` / `user123` (rôle USER, compte du client Ali Ben Salah).

## Démarrage

Technologies : Java 17+, Spring Boot 4.2.0, Spring Cloud 2026.0.0.

Démarrer les services dans cet ordre, chacun dans son dossier, avec `./mvnw spring-boot:run` :

1. config-service, avec la variable d'environnement `JWT_SECRET`
2. discovery-service
3. gateway-service
4. security-service, appareil-service et piece-service (MySQL doit être démarré)
5. notification-service (RabbitMQ doit être démarré) : il crée l'exchange et la file d'attente, il faut donc le démarrer avant reparation-service la première fois
6. reparation-service

RabbitMQ est lancé avec Docker : `docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management` (ensuite `docker start rabbitmq`).

Dans IntelliJ IDEA : ouvrir le dossier racine, chaque service est chargé comme un module Maven.

Les identifiants MySQL par défaut sont `root` sans mot de passe. Pour les changer, définir les variables d'environnement `DB_USERNAME` et `DB_PASSWORD`.

- **Application : http://localhost:8888**
- Interface d'Eureka : http://localhost:8761
- Swagger de appareil-service : http://localhost:8081/swagger-ui.html
- Swagger de piece-service : http://localhost:8082/swagger-ui.html
- Swagger de reparation-service : http://localhost:8083/swagger-ui.html
- Swagger de notification-service : http://localhost:8084/swagger-ui.html
- Swagger de security-service : http://localhost:8085/swagger-ui.html
- Interface de RabbitMQ : http://localhost:15672 (guest / guest)
