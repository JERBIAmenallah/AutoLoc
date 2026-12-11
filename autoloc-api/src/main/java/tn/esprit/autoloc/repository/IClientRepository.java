package tn.esprit.autoloc.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.TopClientDTO;

public interface IClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findFirstByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);

    @Query("SELECT new tn.esprit.autoloc.web.dto.TopClientDTO("
            + "c.idClient, c.nom, c.prenom, c.email, COUNT(r)) "
            + "FROM Client c JOIN c.reservations r "
            + "GROUP BY c.idClient, c.nom, c.prenom, c.email "
            + "ORDER BY COUNT(r) DESC")
    List<TopClientDTO> findTopClientsByReservations(Pageable pageable);
}
