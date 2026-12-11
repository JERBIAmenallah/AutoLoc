package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "Endpoints de gestion des véhicules avec DTOs, validation et affectations")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @Operation(summary = "Créer un nouveau véhicule", description = "Enregistre un véhicule dans le parc automobile à partir d'un DTO validé")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Véhicule créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides fournies (échec de validation)")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<VehiculeDTO> create(@Valid @RequestBody VehiculeDTO dto) {
        return new ResponseEntity<>(vehiculeService.create(dto), HttpStatus.CREATED);
    }

    @Operation(summary = "Obtenir un véhicule par son identifiant", description = "Retourne les détails d'un véhicule sous forme de DTO")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<VehiculeDTO> findById(
            @Parameter(description = "Identifiant unique du véhicule", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(vehiculeService.findById(id));
    }

    @Operation(summary = "Lister tous les véhicules", description = "Retourne la liste de tous les véhicules du parc sous forme de DTOs")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<VehiculeDTO>> findAll() {
        return ResponseEntity.ok(vehiculeService.findAll());
    }

    @Operation(summary = "Mettre à jour un véhicule", description = "Modifie les caractéristiques d'un véhicule existant avec validation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule mis à jour avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "400", description = "Données de mise à jour invalides")
    })
    @PutMapping("/{id}")
    public ResponseEntity<VehiculeDTO> update(
            @Parameter(description = "Identifiant du véhicule à modifier", required = true)
            @PathVariable Long id,
            @Valid @RequestBody VehiculeDTO dto) {
        return ResponseEntity.ok(vehiculeService.update(id, dto));
    }

    @Operation(summary = "Supprimer un véhicule", description = "Supprime définitivement un véhicule du parc")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Véhicule supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteById(
            @Parameter(description = "Identifiant du véhicule à supprimer", required = true)
            @PathVariable Long id) {
        vehiculeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Affecter un équipement à un véhicule", description = "Associe un équipement existant à un véhicule (relation ManyToMany)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Équipement affecté au véhicule avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    })
    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public ResponseEntity<VehiculeDTO> affecterVehiculeAEquipement(
            @Parameter(description = "Identifiant du véhicule", required = true)
            @PathVariable Long idVehicule,
            @Parameter(description = "Identifiant de l'équipement", required = true)
            @PathVariable Long idEquipement) {
        return ResponseEntity.ok(vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement));
    }

    @Operation(summary = "Affecter une maintenance à un véhicule", description = "Associe une maintenance recherchée par sa description à un véhicule identifié par son immatriculation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Maintenance affectée au véhicule avec succès"),
            @ApiResponse(responseCode = "404", description = "Maintenance ou véhicule introuvable"),
            @ApiResponse(responseCode = "400", description = "Paramètres invalides")
    })
    @PutMapping("/affecter-maintenance")
    public ResponseEntity<VehiculeDTO> affecterMaintenanceAvehicule(
            @Parameter(description = "Description de la maintenance", required = true)
            @RequestParam String description,
            @Parameter(description = "Immatriculation du véhicule", required = true)
            @RequestParam String immatriculation) {
        return ResponseEntity.ok(vehiculeService.affecterMaintenanceAvehicule(description, immatriculation));
    }

    @Operation(summary = "Lister les véhicules disponibles par ville, catégorie et période", description = "Requête JPQL excluant les véhicules ayant une réservation chevauchante sur la période demandée")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles récupérée"),
            @ApiResponse(responseCode = "400", description = "Paramètres ou période invalides")
    })
    @GetMapping("/disponibles")
    public ResponseEntity<List<VehiculeDTO>> findVehiculesDisponibles(
            @Parameter(description = "Ville de l'agence", required = true)
            @RequestParam String ville,
            @Parameter(description = "Catégorie du véhicule", required = true)
            @RequestParam CategorieVehicule categorie,
            @Parameter(description = "Date de début (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return ResponseEntity.ok(vehiculeService.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin));
    }
}
