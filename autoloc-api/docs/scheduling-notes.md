# Atelier 8 - Taches Planifiees (Spring Scheduling)

Projet : AutoLoc (`autoloc-api`)  
Etudiant : Amenallah Jerbi (4CC14 - Groupe 1)

## 1. Activation

Ajout de `@EnableScheduling` sur `AutolocApiApplication` pour activer l'execution des methodes `@Scheduled`.

## 2. Services planifies

1. **ContratSchedulerService (`identifierContratsProchesEcheance`)**
   - Cron : `0 0 7 ? * MON-FRI` (du lundi au vendredi a 7h00).
   - Recupere les contrats valides dont la date de fin de reservation est entre aujourd'hui et J+2 (`48h`) via `IContratRepository.findContratsProchesEcheance(...)` et les affiche dans les logs.

2. **VehiculeSchedulerService (`libererVehiculesFinLocation`)**
   - Cron : `0 0 1 * * ?` (chaque jour a 1h00 du matin).
   - Recupere les reservations terminees (`dateFin < aujourd'hui`, hors `TERMINEE` et `ANNULEE`), passe le statut de la reservation a `TERMINEE` et remet le vehicule associe a `DISPONIBLE`.

3. **Exercices de seance**
   - `VehiculeSchedulerService.afficherVehicules()` (`0 0 9 ? * MON`) : affiche l'immatriculation et la marque des vehicules crees durant l'annee courante (`dateCreation` avec `@CreationTimestamp`).
   - `ReservationSchedulerService.verifierReservations()` (`0 0 9 * * ?`) : passe a `TERMINEE` les reservations dont `dateFin` est aujourd'hui.

## 3. Tests

- Tests unitaires dans `SchedulerServicesTest` (12 tests) passes avec Maven (`mvnw test`).
- Captures dans `docs/captures_atelier8/`.
