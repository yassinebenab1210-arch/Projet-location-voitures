package tn.fst.location_voitures.service;

import tn.fst.location_voitures.dto.ContratRequest;
import tn.fst.location_voitures.dto.RetourRequest;
import tn.fst.location_voitures.entity.Contrat;
import tn.fst.location_voitures.entity.Paiement;
import tn.fst.location_voitures.entity.Reservation;
import tn.fst.location_voitures.entity.Vehicule;
import tn.fst.location_voitures.enums.StatutContrat;
import tn.fst.location_voitures.enums.StatutReservation;
import tn.fst.location_voitures.enums.StatutVehicule;
import tn.fst.location_voitures.exception.BusinessException;
import tn.fst.location_voitures.exception.ResourceNotFoundException;
import tn.fst.location_voitures.repository.ContratRepository;
import tn.fst.location_voitures.repository.ReservationRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratService {

    private final ContratRepository contratRepository;
    private final ReservationRepository reservationRepository;
    private final EntityManager entityManager;

    public List<Contrat> findAll() {
        return contratRepository.findAll();
    }

    public Contrat findById(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat introuvable avec l'id " + id));
    }

    public List<Contrat> findByStatut(StatutContrat statut) {
        return contratRepository.findByStatut(statut);
    }

    public List<Contrat> findByStatutEtClient(StatutContrat statut, Long clientId) {
        return contratRepository.findByStatutAndReservationClientId(statut, clientId);
    }

    public List<Contrat> findByClient(Long clientId) {
        return contratRepository.findByReservationClientId(clientId);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Contrat creer(ContratRequest request) {
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Réservation introuvable avec l'id " + request.getReservationId()));

        if (reservation.getStatut() != StatutReservation.CONFIRMEE) {
            throw new BusinessException("Un contrat ne peut être créé qu'à partir d'une réservation confirmée");
        }
        LocalDate aujourdhui = LocalDate.now();
        if (aujourdhui.isBefore(reservation.getDateDebut())) {
            throw new BusinessException("Le contrat ne peut être créé qu'à partir de la date de début de la réservation");
        }
        if (aujourdhui.isAfter(reservation.getDateFin())) {
            throw new BusinessException("La période de cette réservation est terminée");
        }
        if (contratRepository.existsByReservationId(reservation.getId())) {
            throw new BusinessException("Un contrat existe déjà pour cette réservation");
        }

        // verrou + relecture : le statut du véhicule doit être à jour
        Vehicule vehicule = reservation.getVehicule();
        reservationRepository.verrouillerVehicule(vehicule.getId());
        entityManager.refresh(vehicule);
        if (vehicule.getStatut() == StatutVehicule.LOUE) {
            throw new BusinessException("Le véhicule est déjà loué");
        }
        if (vehicule.getStatut() == StatutVehicule.EN_MAINTENANCE) {
            throw new BusinessException("Le véhicule est en maintenance");
        }
        if (reservation.getClient().getDateExpirationPermis().isBefore(reservation.getDateFin())) {
            throw new BusinessException("Le permis du client expire avant la fin de la location");
        }

        Contrat contrat = Contrat.builder()
                .reservation(reservation)
                .dateDebut(reservation.getDateDebut())
                .dateFin(reservation.getDateFin())
                .montantTotal(calculerMontant(reservation))
                .kilometrageDepart(vehicule.getKilometrage())
                .statut(StatutContrat.EN_COURS)
                .build();

        vehicule.setStatut(StatutVehicule.LOUE);

        return contratRepository.save(contrat);
    }

    @Transactional
    public Contrat cloturer(Long id, RetourRequest request) {
        Contrat contrat = findById(id);

        if (contrat.getStatut() == StatutContrat.TERMINE) {
            throw new BusinessException("Ce contrat est déjà terminé");
        }
        if (request.getKilometrageRetour() < contrat.getKilometrageDepart()) {
            throw new BusinessException("Le kilométrage au retour ("
                    + request.getKilometrageRetour()
                    + ") est inférieur au kilométrage de départ ("
                    + contrat.getKilometrageDepart() + ")");
        }
        BigDecimal paye = contrat.getPaiements().stream()
                .map(Paiement::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (paye.compareTo(contrat.getMontantTotal()) < 0) {
            throw new BusinessException("Le contrat n'est pas soldé : reste "
                    + contrat.getMontantTotal().subtract(paye) + " DT");
        }
        contrat.setKilometrageRetour(request.getKilometrageRetour());
        contrat.setStatut(StatutContrat.TERMINE);
        contrat.getReservation().setStatut(StatutReservation.TERMINEE);

        Vehicule vehicule = contrat.getReservation().getVehicule();
        vehicule.setKilometrage(request.getKilometrageRetour());
        vehicule.setStatut(StatutVehicule.DISPONIBLE);

        return contratRepository.save(contrat);
    }

    @Transactional
    public void supprimer(Long id) {
        Contrat contrat = findById(id);

        if (!contrat.getPaiements().isEmpty()) {
            throw new BusinessException("Impossible de supprimer un contrat qui a déjà des paiements");
        }
        if (contrat.getStatut() == StatutContrat.EN_COURS) {
            Vehicule vehicule = contrat.getReservation().getVehicule();
            vehicule.setStatut(StatutVehicule.DISPONIBLE);
        }
        contratRepository.delete(contrat);
    }

    // montant = nombre de jours x prix par jour de la catégorie.
    // Le jour de fin est compté (comme pour le chevauchement et le taux d'occupation) :
    // du 05 au 09 = 5 jours.
    private BigDecimal calculerMontant(Reservation reservation) {
        long jours = ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin()) + 1;
        BigDecimal prixParJour = reservation.getVehicule().getCategorie().getPrixParJour();
        return prixParJour.multiply(BigDecimal.valueOf(jours));
    }
}
