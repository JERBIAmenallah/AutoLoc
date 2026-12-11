package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.AgenceMapper;
import tn.esprit.autoloc.web.mapper.ClientMapper;
import tn.esprit.autoloc.web.mapper.ContratMapper;
import tn.esprit.autoloc.web.mapper.EquipementMapper;
import tn.esprit.autoloc.web.mapper.MaintenanceMapper;
import tn.esprit.autoloc.web.mapper.PaiementMapper;
import tn.esprit.autoloc.web.mapper.ReservationMapper;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KeywordsJpqlQueriesTest {

    @Mock
    private IContratRepository contratRepository;
    @Mock
    private IReservationRepository reservationRepository;
    @Mock
    private IAgenceRepository agenceRepository;
    @Mock
    private IVehiculeRepository vehiculeRepository;
    @Mock
    private IClientRepository clientRepository;
    @Mock
    private IEquipementRepository equipementRepository;
    @Mock
    private IMaintenanceRepository maintenanceRepository;

    private ContratServiceImpl contratService;
    private ReservationServiceImpl reservationService;
    private AgenceServiceImpl agenceService;
    private VehiculeServiceImpl vehiculeService;
    private ClientServiceImpl clientService;

    @BeforeEach
    void setUp() {
        ContratMapper contratMapper = new ContratMapper(new PaiementMapper());
        ReservationMapper reservationMapper = new ReservationMapper(contratMapper);
        VehiculeMapper vehiculeMapper = new VehiculeMapper(new EquipementMapper(), new MaintenanceMapper());

        contratService = new ContratServiceImpl(contratRepository, reservationRepository, contratMapper);
        reservationService = new ReservationServiceImpl(
                reservationRepository, clientRepository, vehiculeRepository, contratRepository,
                reservationMapper, contratMapper);
        agenceService = new AgenceServiceImpl(agenceRepository, new AgenceMapper());
        vehiculeService = new VehiculeServiceImpl(
                vehiculeRepository, equipementRepository, maintenanceRepository, vehiculeMapper);
        clientService = new ClientServiceImpl(clientRepository, new ClientMapper());
    }

    @Test
    void testContratsParNomEtPrenomClient() {
        Contrat contrat = new Contrat();
        contrat.setIdContrat(1L);
        contrat.setDateSignature(LocalDate.of(2026, 12, 10));
        contrat.setMontantTotal(new BigDecimal("450.00"));
        contrat.setValide(true);

        when(contratRepository.findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(
                "Trabelsi", "Yassine")).thenReturn(List.of(contrat));

        List<ContratDTO> result = contratService.findByClientNomAndPrenom("Trabelsi", "Yassine");

        assertEquals(1, result.size());
        assertEquals(new BigDecimal("450.00"), result.get(0).getMontantTotal());
    }

    @Test
    void testReservationsClientVehiculeDateFinBetweenDesc() {
        LocalDate d1 = LocalDate.of(2026, 12, 1);
        LocalDate d2 = LocalDate.of(2026, 12, 31);

        Client c = new Client();
        c.setIdClient(3L);
        c.setNom("Trabelsi");
        c.setPrenom("Yassine");

        Vehicule v = new Vehicule();
        v.setIdVehicule(2L);
        v.setImmatriculation("123-TN-4567");

        Reservation r1 = new Reservation();
        r1.setIdReservation(10L);
        r1.setDateDebut(LocalDate.of(2026, 12, 15));
        r1.setDateFin(LocalDate.of(2026, 12, 20));
        r1.setStatut(StatutReservation.CONFIRMEE);
        r1.setClient(c);
        r1.setVehicule(v);

        Reservation r2 = new Reservation();
        r2.setIdReservation(9L);
        r2.setDateDebut(LocalDate.of(2026, 12, 5));
        r2.setDateFin(LocalDate.of(2026, 12, 10));
        r2.setStatut(StatutReservation.CONFIRMEE);
        r2.setClient(c);
        r2.setVehicule(v);

        when(reservationRepository.findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                3L, 2L, d1, d2)).thenReturn(List.of(r1, r2));

        List<ReservationResponseDTO> result =
                reservationService.findByClientAndVehiculeAndDateFinBetween(3L, 2L, d1, d2);

        assertEquals(2, result.size());
        assertEquals(10L, result.get(0).getIdReservation());
        assertEquals(9L, result.get(1).getIdReservation());
    }

    @Test
    void testAgencesContratMontantSuperieur() {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("AutoLoc Tunis Centre");
        agence.setVille("Tunis");
        agence.setAdresse("Avenue Habib Bourguiba");

        when(agenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(
                new BigDecimal("300.00"))).thenReturn(List.of(agence));

        List<AgenceDTO> result = agenceService.findByContratMontantTotalGreaterThan(new BigDecimal("300.00"));

        assertEquals(1, result.size());
        assertEquals("Tunis", result.get(0).getVille());
    }

    @Test
    void testVehiculesDisponibles() {
        LocalDate debut = LocalDate.of(2026, 12, 20);
        LocalDate fin = LocalDate.of(2026, 12, 25);

        Vehicule v = new Vehicule();
        v.setIdVehicule(2L);
        v.setImmatriculation("123-TN-4567");
        v.setMarque("Toyota");
        v.setModele("Yaris");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal("75.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);

        when(vehiculeRepository.findVehiculesDisponibles("Tunis", CategorieVehicule.CITADINE, debut, fin))
                .thenReturn(List.of(v));

        List<VehiculeDTO> result =
                vehiculeService.findVehiculesDisponibles("Tunis", CategorieVehicule.CITADINE, debut, fin);

        assertEquals(1, result.size());
        assertEquals("123-TN-4567", result.get(0).getImmatriculation());
    }

    @Test
    void testChiffreAffairesParAgence() {
        ChiffreAffairesAgenceDTO ca = new ChiffreAffairesAgenceDTO(
                1L, "AutoLoc Tunis Centre", "Tunis", new BigDecimal("1250.00"));

        when(agenceRepository.calculerChiffreAffairesParAgence()).thenReturn(List.of(ca));

        List<ChiffreAffairesAgenceDTO> result = agenceService.calculerChiffreAffairesParAgence();

        assertEquals(1, result.size());
        assertEquals(new BigDecimal("1250.00"), result.get(0).getChiffreAffaires());
    }

    @Test
    void testContratsEcheanceSousNHeures() {
        LocalDate maintenant = LocalDate.now();
        LocalDate dateLimite = maintenant.plusDays(2);
        List<StatutReservation> statutsExclus = List.of(StatutReservation.TERMINEE, StatutReservation.ANNULEE);

        Contrat c = new Contrat();
        c.setIdContrat(5L);
        c.setDateSignature(maintenant.minusDays(2));
        c.setMontantTotal(new BigDecimal("300.00"));
        c.setValide(true);

        when(contratRepository.findContratsEcheanceSousNHeures(maintenant, dateLimite, statutsExclus))
                .thenReturn(List.of(c));

        List<ContratDTO> result = contratService.findContratsEcheanceSousNHeures(48);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getIdContrat());
        assertThrows(IllegalArgumentException.class, () -> contratService.findContratsEcheanceSousNHeures(0));
    }

    @Test
    void testTop5Clients() {
        TopClientDTO top = new TopClientDTO(3L, "Trabelsi", "Yassine", "yassine.trabelsi@esprit.tn", 4L);

        when(clientRepository.findTopClientsByReservations(PageRequest.of(0, 5)))
                .thenReturn(List.of(top));

        List<TopClientDTO> result = clientService.findTop5Clients();

        assertEquals(1, result.size());
        assertEquals(4L, result.get(0).getNombreReservations());
        verify(clientRepository).findTopClientsByReservations(PageRequest.of(0, 5));
    }
}
