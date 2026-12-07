package tn.fst.location_voitures.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.fst.location_voitures.dto.ReservationRequest;
import tn.fst.location_voitures.entity.Client;
import tn.fst.location_voitures.entity.Reservation;
import tn.fst.location_voitures.entity.Vehicule;
import tn.fst.location_voitures.enums.StatutReservation;
import tn.fst.location_voitures.enums.StatutVehicule;
import tn.fst.location_voitures.exception.BusinessException;
import tn.fst.location_voitures.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// base de données simulée : aucun MySQL nécessaire
class ReservationServiceTest {

    private final ReservationRepository repository = mock(ReservationRepository.class);
    private final ReservationService service = new ReservationService(repository);

    private final Client client = new Client();
    private final Vehicule vehicule = new Vehicule();
    private final LocalDate demain = LocalDate.now().plusDays(1);

    @BeforeEach
    void setUp() {
        client.setDateExpirationPermis(LocalDate.now().plusYears(1));
        vehicule.setId(1L);
        when(repository.findClient(1L)).thenReturn(Optional.of(client));
        when(repository.findVehicule(1L)).thenReturn(Optional.of(vehicule));
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    private ReservationRequest demande(LocalDate debut, LocalDate fin) {
        ReservationRequest request = new ReservationRequest();
        request.setClientId(1L);
        request.setVehiculeId(1L);
        request.setDateDebut(debut);
        request.setDateFin(fin);
        return request;
    }

    private void refuse(LocalDate debut, LocalDate fin) {
        assertThrows(BusinessException.class, () -> service.creer(demande(debut, fin)));
    }

    @Test
    void nouvelleReservationEnAttente() {
        Reservation reservation = service.creer(demande(demain, demain.plusDays(3)));
        assertEquals(StatutReservation.EN_ATTENTE, reservation.getStatut());
    }

    @Test
    void debutAujourdhuiAccepte() {
        service.creer(demande(LocalDate.now(), demain));
    }

    @Test
    void debutDansLePasseRefuse() {
        refuse(LocalDate.now().minusDays(1), demain);
    }

    @Test
    void finAvantDebutRefusee() {
        refuse(demain.plusDays(2), demain);
    }

    @Test
    void permisExpireRefuse() {
        client.setDateExpirationPermis(demain);
        refuse(demain, demain.plusDays(2));
    }

    @Test
    void vehiculeEnMaintenanceRefuse() {
        vehicule.setStatut(StatutVehicule.EN_MAINTENANCE);
        refuse(demain, demain.plusDays(2));
    }

    @Test
    void chevauchementRefuse() {
        when(repository.existeChevauchement(1L, demain, demain.plusDays(2), null)).thenReturn(true);
        refuse(demain, demain.plusDays(2));
    }
}
