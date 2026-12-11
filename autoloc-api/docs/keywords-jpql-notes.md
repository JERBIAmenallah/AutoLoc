# Atelier 9 - Requetes Spring Data JPA (Keywords & JPQL)

Projet : AutoLoc (`autoloc-api`)  
Etudiant : Amenallah Jerbi (4CC14 - Groupe 1)

## 1. Requetes Keywords (sans @Query)

1. **Contrats d'un client (par nom et prenom)**
   - Repository : `IContratRepository.findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(nom, prenom)`
   - Endpoint : `GET /api/contrats/client?nom=...&prenom=...`

2. **Reservations d'un client pour un vehicule (dateFin entre deux dates, tri decroissant)**
   - Repository : `IReservationRepository.findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(idClient, idVehicule, dateDebut, dateFin)`
   - Endpoint : `GET /api/reservations/recherche?idClient=...&idVehicule=...&dateDebut=...&dateFin=...`

3. **Agences ayant un contrat dont le montant total depasse un seuil**
   - Repository : `IAgenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)`
   - Endpoint : `GET /api/agences/contrat-montant-superieur?montant=...`

## 2. Requetes JPQL (@Query)

1. **Vehicules disponibles par ville, categorie et periode (hors reservations chevauchantes)**
   - Repository : `IVehiculeRepository.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin)`
   - Endpoint : `GET /api/vehicules/disponibles?ville=...&categorie=...&dateDebut=...&dateFin=...`

2. **Chiffre d'affaires par agence**
   - Repository : `IAgenceRepository.calculerChiffreAffairesParAgence()` (retourne `ChiffreAffairesAgenceDTO`)
   - Endpoint : `GET /api/agences/chiffre-affaires`

3. **Contrats arrivant a echeance sous N heures**
   - Repository : `IContratRepository.findContratsEcheanceSousNHeures(maintenant, dateLimite, statutsExclus)`
   - Endpoint : `GET /api/contrats/echeance?heures=48`

4. **Top 5 des clients par nombre de reservations**
   - Repository : `IClientRepository.findTopClientsByReservations(PageRequest.of(0, 5))` (retourne `TopClientDTO`)
   - Endpoint : `GET /api/clients/top5`

## 3. Tests et captures

- Tests unitaires : `KeywordsJpqlQueriesTest` (7 tests) passes avec Maven (`mvnw test`).
- Collection Postman : `AutoLoc_Atelier9.postman_collection.json`.
- Captures des tests Swagger / API dans `docs/captures_atelier9/`.
