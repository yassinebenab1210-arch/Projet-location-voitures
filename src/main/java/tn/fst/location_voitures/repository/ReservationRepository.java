package tn.fst.location_voitures.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.fst.location_voitures.entity.Client;
import tn.fst.location_voitures.entity.Reservation;
import tn.fst.location_voitures.entity.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClientIdOrderByDateDebutDesc(Long clientId);

    List<Reservation> findByVehiculeIdOrderByDateDebutDesc(Long vehiculeId);

    // deux périodes se croisent si chacune commence avant (ou le jour) de la fin de l'autre.
    // reservationExclue : la réservation en cours de modification (null à la création)
    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.vehicule.id = :vehiculeId
              AND r.statut NOT IN (tn.fst.location_voitures.enums.StatutReservation.ANNULEE,
                  tn.fst.location_voitures.enums.StatutReservation.TERMINEE)
              AND r.dateDebut <= :fin
              AND r.dateFin >= :debut
              AND (:reservationExclue IS NULL OR r.id <> :reservationExclue)
            """)
    boolean existeChevauchement(@Param("vehiculeId") Long vehiculeId,
                                @Param("debut") LocalDate debut,
                                @Param("fin") LocalDate fin,
                                @Param("reservationExclue") Long reservationExclue);

    @Query("""
            SELECT v FROM Vehicule v
            WHERE v.statut <> tn.fst.location_voitures.enums.StatutVehicule.EN_MAINTENANCE
              AND NOT EXISTS (
                  SELECT r.id FROM Reservation r
                  WHERE r.vehicule = v
                    AND r.statut NOT IN (tn.fst.location_voitures.enums.StatutReservation.ANNULEE,
                  tn.fst.location_voitures.enums.StatutReservation.TERMINEE)
                    AND r.dateDebut <= :fin
                    AND r.dateFin >= :debut)
            """)
    List<Vehicule> findVehiculesDisponibles(@Param("debut") LocalDate debut,
                                            @Param("fin") LocalDate fin);

    // lectures placées ici pour ne pas créer ClientRepository et VehiculeRepository,
    // qui relèvent des modules Client et Véhicule
    @Query("SELECT c FROM Client c WHERE c.id = :id")
    Optional<Client> findClient(@Param("id") Long id);

    @Query("SELECT v FROM Vehicule v WHERE v.id = :id")
    Optional<Vehicule> findVehicule(@Param("id") Long id);

    // verrouille la ligne du véhicule jusqu'à la fin de la transaction :
    // deux réservations simultanées du même véhicule passent l'une après l'autre
    // SQL natif : le "FOR UPDATE OF" généré par Hibernate est refusé par MariaDB (XAMPP)
    @Query(value = "SELECT id FROM vehicule WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<Long> verrouillerVehicule(@Param("id") Long id);
}
