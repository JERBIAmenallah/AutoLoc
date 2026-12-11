package tn.esprit.autoloc.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    @Query("SELECT new tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO("
            + "a.idAgence, a.nom, a.ville, SUM(c.montantTotal)) "
            + "FROM Contrat c JOIN c.reservation r JOIN r.vehicule v JOIN v.agence a "
            + "GROUP BY a.idAgence, a.nom, a.ville "
            + "ORDER BY SUM(c.montantTotal) DESC")
    List<ChiffreAffairesAgenceDTO> calculerChiffreAffairesParAgence();
}
