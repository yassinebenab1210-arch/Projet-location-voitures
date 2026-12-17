package tn.fst.location_voitures.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.location_voitures.dto.ReservationRequest;
import tn.fst.location_voitures.entity.Client;
import tn.fst.location_voitures.entity.Reservation;
import tn.fst.location_voitures.entity.Vehicule;
import tn.fst.location_voitures.enums.StatutReservation;
import tn.fst.location_voitures.enums.StatutVehicule;
import tn.fst.location_voitures.exception.BusinessException;
import tn.fst.location_voitures.exception.ResourceNotFoundException;
import tn.fst.location_voitures.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id " + id));
    }

    public List<Reservation> findByClient(Long clientId) {
        chercherClient(clientId);
        return reservationRepository.findByClientIdOrderByDateDebutDesc(clientId);
    }

    public List<Reservation> findByVehicule(Long vehiculeId) {
        chercherVehicule(vehiculeId);
        return reservationRepository.findByVehiculeIdOrderByDateDebutDesc(vehiculeId);
    }

    public List<Vehicule> vehiculesDisponibles(LocalDate debut, LocalDate fin) {
        verifierDates(debut, fin);
        return reservationRepository.findVehiculesDisponibles(debut, fin);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reservation creer(ReservationRequest request) {
        verifierPasDansLePasse(request.getDateDebut());
        Client client = chercherClient(request.getClientId());
        Vehicule vehicule = verrouillerVehicule(request.getVehiculeId());
        verifierRegles(client, vehicule, request.getDateDebut(), request.getDateFin(), null);

        // statut EN_ATTENTE et date de réservation : valeurs par défaut de l'entité
        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(request.getDateDebut());
        reservation.setDateFin(request.getDateFin());
        return reservationRepository.save(reservation);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reservation modifier(Long id, ReservationRequest request) {
        Reservation reservation = findById(id);
        verifierSansContrat(reservation, "modifier");
        if (reservation.getStatut() == StatutReservation.ANNULEE
                || reservation.getStatut() == StatutReservation.TERMINEE) {
            throw new BusinessException("Une réservation annulée ou terminée ne peut pas être modifiée");
        }

        // une location déjà commencée garde sa date de début
        if (!request.getDateDebut().equals(reservation.getDateDebut())) {
            verifierPasDansLePasse(request.getDateDebut());
        }
        Client client = chercherClient(request.getClientId());
        Vehicule vehicule = verrouillerVehicule(request.getVehiculeId());
        verifierRegles(client, vehicule, request.getDateDebut(), request.getDateFin(), id);

        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(request.getDateDebut());
        reservation.setDateFin(request.getDateFin());
        // une réservation confirmée puis modifiée doit être confirmée à nouveau
        if (reservation.getStatut() == StatutReservation.CONFIRMEE) {
            reservation.setStatut(StatutReservation.EN_ATTENTE);
        }
        return reservationRepository.save(reservation);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reservation confirmer(Long id) {
        Reservation reservation = findById(id);
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new BusinessException("Seule une réservation en attente peut être confirmée");
        }
        // la situation a pu changer depuis la création (maintenance, permis...)
        verifierPasDansLePasse(reservation.getDateDebut());
        verifierRegles(reservation.getClient(), verrouillerVehicule(reservation.getVehicule().getId()),
                reservation.getDateDebut(), reservation.getDateFin(), id);

        reservation.setStatut(StatutReservation.CONFIRMEE);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation annuler(Long id) {
        Reservation reservation = findById(id);
        verifierSansContrat(reservation, "annuler");
        if (reservation.getStatut() == StatutReservation.ANNULEE
                || reservation.getStatut() == StatutReservation.TERMINEE) {
            throw new BusinessException("Cette réservation est déjà annulée ou terminée");
        }
        reservation.setStatut(StatutReservation.ANNULEE);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public void supprimer(Long id) {
        Reservation reservation = findById(id);
        verifierSansContrat(reservation, "supprimer");
        reservationRepository.delete(reservation);
    }

    private Client chercherClient(Long id) {
        return reservationRepository.findClient(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id " + id));
    }

    private Vehicule chercherVehicule(Long id) {
        return reservationRepository.findVehicule(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id " + id));
    }

    private Vehicule verrouillerVehicule(Long id) {
        reservationRepository.verrouillerVehicule(id);
        return chercherVehicule(id);
    }

    private void verifierPasDansLePasse(LocalDate debut) {
        if (debut.isBefore(LocalDate.now())) {
            throw new BusinessException("La date de début ne peut pas être dans le passé");
        }
    }

    private void verifierDates(LocalDate debut, LocalDate fin) {
        if (!fin.isAfter(debut)) {
            throw new BusinessException("La date de fin doit être postérieure à la date de début");
        }
    }

    private void verifierRegles(Client client, Vehicule vehicule, LocalDate debut, LocalDate fin,
                                Long reservationExclue) {
        verifierDates(debut, fin);
        // le permis doit rester valide jusqu'à la fin de la location
        if (client.getDateExpirationPermis().isBefore(fin)) {
            throw new BusinessException("Le permis du client expire avant la fin de la location");
        }
        if (vehicule.getStatut() == StatutVehicule.EN_MAINTENANCE) {
            throw new BusinessException("Le véhicule est en maintenance");
        }
        if (reservationRepository.existeChevauchement(vehicule.getId(), debut, fin, reservationExclue)) {
            throw new BusinessException("Le véhicule est déjà réservé sur cette période");
        }
    }

    private void verifierSansContrat(Reservation reservation, String action) {
        if (reservation.getContrat() != null) {
            throw new BusinessException("Impossible de " + action + " une réservation qui a un contrat");
        }
    }
}
