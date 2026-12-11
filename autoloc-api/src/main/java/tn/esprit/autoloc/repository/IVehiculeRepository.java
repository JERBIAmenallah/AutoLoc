package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    Optional<Vehicule> findByImmatriculation(String immatriculation);

    List<Vehicule> findByDateCreationBetween(LocalDate debut, LocalDate fin);

    @Query("SELECT v FROM Vehicule v JOIN v.agence a "
            + "WHERE LOWER(a.ville) = LOWER(:ville) "
            + "AND v.categorie = :categorie "
            + "AND v.statut = tn.esprit.autoloc.domain.StatutVehicule.DISPONIBLE "
            + "AND NOT EXISTS ("
            + "SELECT r FROM Reservation r "
            + "WHERE r.vehicule = v "
            + "AND r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE "
            + "AND r.dateDebut <= :dateFin "
            + "AND r.dateFin >= :dateDebut"
            + ")")
    List<Vehicule> findVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);
}
