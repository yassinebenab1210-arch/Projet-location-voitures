package tn.fst.location_voitures.repository;

import tn.fst.location_voitures.entity.Contrat;
import tn.fst.location_voitures.enums.StatutContrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {

    // verrouille la ligne du contrat jusqu'à la fin de la transaction
    @Query(value = "SELECT id FROM contrats WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<Long> verrouiller(@Param("id") Long id);

    boolean existsByReservationId(Long reservationId);

    Optional<Contrat> findByReservationId(Long reservationId);

    List<Contrat> findByStatut(StatutContrat statut);

    List<Contrat> findByReservationClientId(Long clientId);

    List<Contrat> findByStatutAndReservationClientId(StatutContrat statut, Long clientId);
}
