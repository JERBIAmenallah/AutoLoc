# Note de Synthèse — Atelier 9 : Spring Data JPA (Keywords & JPQL)

**Projet :** AutoLoc (`autoloc-api`)  
**Module :** UP Architecture des Systèmes d'Information (ASI)  
**Étudiant :** JERBI Amenallah (Groupe 1 - 4CC14)  

---

## 1. Requêtes Keywords (sans `@Query`)

| # | Besoin métier | Repository & Méthode | Endpoint exposé |
| :-: | :--- | :--- | :--- |
| 1 | Contrats d'un client par nom et prénom | `IContratRepository.findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(nom, prenom)` | `GET /api/contrats/client?nom=...&prenom=...` |
| 2 | Réservations d'un client pour un véhicule avec `dateFin` entre deux dates (DESC) | `IReservationRepository.findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(...)` | `GET /api/reservations/recherche?idClient=...&idVehicule=...&dateDebut=...&dateFin=...` |
| 3 | Agences ayant un contrat de montant supérieur à un seuil | `IAgenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)` | `GET /api/agences/contrat-montant-superieur?montant=...` |

---

## 2. Requêtes JPQL (`@Query`)

| # | Besoin métier | Repository & Méthode | Endpoint exposé |
| :-: | :--- | :--- | :--- |
| 4 | Véhicules disponibles par ville, catégorie et période (sans réservation chevauchante) | `IVehiculeRepository.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin)` | `GET /api/vehicules/disponibles?ville=...&categorie=...&dateDebut=...&dateFin=...` |
| 5 | Chiffre d'affaires (somme des montants de contrats) par agence | `IAgenceRepository.calculerChiffreAffairesParAgence()` (`ChiffreAffairesAgenceDTO`) | `GET /api/agences/chiffre-affaires` |
| 6 | Contrats arrivant à échéance sous N heures | `IContratRepository.findContratsEcheanceSousNHeures(maintenant, dateLimite, statutsExclus)` | `GET /api/contrats/echeance?heures=48` |
| 7 | Top 5 des clients par nombre de réservations | `IClientRepository.findTopClientsByReservations(PageRequest.of(0, 5))` (`TopClientDTO`) | `GET /api/clients/top5` |

---

## 3. Tests & Preuves

- **Tests unitaires :** `KeywordsJpqlQueriesTest` (7 tests) + suites existantes → **29 tests exécutés, 0 échec (`BUILD SUCCESS`)**.
- **Tests live (Hibernate 6 + MySQL `autoloc_db`) :** les 7 endpoints retournent `200 OK` avec réponses DTO JSON vérifiées.
- **Collection Postman :** `AutoLoc_Atelier9.postman_collection.json`
- **Captures d'écran :** `docs/captures_atelier9/` (`01_swagger_ui_atelier9.png`, `02_keywords_tests_live.png`, `03_jpql_tests_live.png`).
