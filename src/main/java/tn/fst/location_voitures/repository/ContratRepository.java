package tn.fst.location_voitures.repository;

import tn.fst.location_voitures.entity.Contrat;
import tn.fst.location_voitures.enums.StatutContrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {

    boolean existsByReservationId(Long reservationId);

    Optional<Contrat> findByReservationId(Long reservationId);

    List<Contrat> findByStatut(StatutContrat statut);

    List<Contrat> findByReservationClientId(Long clientId);
}
