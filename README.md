# Projet location de voitures

Application de gestion de location de voitures : API REST **Spring Boot 4** + **MySQL** (XAMPP).

## Prérequis
- Java 17
- MySQL / MariaDB (XAMPP), utilisateur `root` sans mot de passe
- Port 8080 libre (si Oracle XE est installé, arrêter ses services : il utilise aussi le 8080)

## Lancer le projet
1. Démarrer MySQL dans XAMPP.
2. Lancer l'application :
   ```bash
   ./mvnw spring-boot:run        # Windows : .\mvnw.cmd spring-boot:run
   ```
   La base `location_voitures` et les tables sont créées automatiquement (`ddl-auto=update`).
3. (Facultatif) Données de test : phpMyAdmin > base `location_voitures` > Importer `import_data.sql`.
4. Swagger : http://localhost:8080/swagger-ui/index.html — appeler `POST /api/auth/login`, puis bouton **Authorize** et coller le `token`.
5. Postman : importer `postman/location-voitures.postman_collection.json`, puis lancer **0. Authentification > Login admin** (le jeton est enregistré pour toutes les autres requêtes).
6. Frontend React : voir `frontend/README.md` (`npm install` puis `npm run dev`, http://localhost:5173).

## Authentification (JWT)
Toutes les routes `/api/**` demandent un jeton, sauf `POST /api/auth/login`.

```http
POST /api/auth/login
{ "email": "admin@rentcar.tn", "motDePasse": "admin123" }
```
Réponse : `{ "token": "...", "nom": "...", "role": "ADMIN" }` → envoyer ensuite l'en-tête `Authorization: Bearer <token>`.

Comptes créés automatiquement au premier démarrage :

| Email | Mot de passe | Rôle |
|---|---|---|
| admin@rentcar.tn | admin123 | ADMIN : tout |
| agent@rentcar.tn | agent123 | AGENT : clients, réservations, contrats, paiements (pas de suppression, pas de statistiques, pas de gestion des véhicules/catégories) |

## Modules et endpoints

| Module | Endpoints |
|---|---|
| Catégories | `GET/POST /api/categories`, `GET/PUT/DELETE /api/categories/{id}` |
| Clients | `GET /api/clients?nom=&cin=`, `POST /api/clients`, `GET/PUT/DELETE /api/clients/{id}` |
| Véhicules | `GET /api/vehicules?categorieId=&marque=&statut=`, `POST /api/vehicules`, `GET/PUT/DELETE /api/vehicules/{id}` |
| Réservations | `GET/POST /api/reservations`, `GET/PUT/DELETE /api/reservations/{id}`, `PUT /{id}/confirmer`, `PUT /{id}/annuler`, `GET /client/{id}`, `GET /vehicule/{id}`, `GET /disponibilites?debut=&fin=` |
| Contrats | `GET /api/contrats?statut=&clientId=`, `POST /api/contrats`, `GET/DELETE /api/contrats/{id}`, `PUT /{id}/retour`, `GET /{id}/paiements`, `GET /{id}/situation` |
| Paiements | `GET/POST /api/paiements`, `GET/DELETE /api/paiements/{id}` |
| Authentification | `POST /api/auth/login`, `GET /api/auth/me` |
| Statistiques | `GET /api/statistiques/revenus-mensuels`, `/reservations-mensuelles`, `/vehicules-plus-loues`, `/taux-occupation?dateDebut=&dateFin=` |

## Scénario complet
1. Créer une catégorie, un client, un véhicule.
2. Créer une réservation (statut `EN_ATTENTE`), puis la confirmer (`CONFIRMEE`).
3. Créer le contrat : montant = nombre de jours (jour de fin compris) × prix par jour de la catégorie, véhicule `LOUE`.
4. Ajouter un ou plusieurs paiements (somme ≤ montant du contrat).
5. Retour du véhicule : contrat `TERMINE`, réservation `TERMINEE`, véhicule `DISPONIBLE`, kilométrage mis à jour.
6. Consulter les statistiques.

## Codes d'erreur
- `400` : champs invalides ou JSON mal formé
- `401` : non connecté ou jeton expiré
- `403` : action réservée à l'administrateur
- `404` : ressource introuvable
- `409` : règle de gestion non respectée (doublon, chevauchement, permis expiré, paiement trop élevé…)

## Équipe
| Étudiant | Module |
|---|---|
| E1 – Yassine | Clients + Véhicules et catégories |
| E2 – Mohamed | Réservations et disponibilités |
| E3 – Yahya | Contrats + Paiements |
| E4 – Aziz | Statistiques + partie commune |
