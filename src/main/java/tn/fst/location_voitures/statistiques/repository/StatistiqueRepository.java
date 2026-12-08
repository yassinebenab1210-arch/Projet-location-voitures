
package tn.fst.location_voitures.statistiques.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import tn.fst.location_voitures.enums.StatutContrat;
import tn.fst.location_voitures.entity.Reservation;
import tn.fst.location_voitures.enums.StatutReservation;

import java.util.List;

public interface StatistiqueRepository extends JpaRepository<Reservation, Long> {

    // 1. Revenus mensuels
    @Query("""
        SELECT FUNCTION('YEAR', p.datePaiement),
               FUNCTION('MONTH', p.datePaiement),
               SUM(p.montant)
        FROM Paiement p
        GROUP BY FUNCTION('YEAR', p.datePaiement),
                 FUNCTION('MONTH', p.datePaiement)
        ORDER BY FUNCTION('YEAR', p.datePaiement),
                 FUNCTION('MONTH', p.datePaiement)
    """)
    List<Object[]> obtenirRevenusMensuels();


    // 2. Nombre de réservations par mois
    @Query("""
        SELECT FUNCTION('YEAR', r.dateReservation),
               FUNCTION('MONTH', r.dateReservation),
               COUNT(r.id)
        FROM Reservation r
        WHERE r.statut <> :statutAnnule
        GROUP BY FUNCTION('YEAR', r.dateReservation),
                 FUNCTION('MONTH', r.dateReservation)
        ORDER BY FUNCTION('YEAR', r.dateReservation),
                 FUNCTION('MONTH', r.dateReservation)
    """)
    List<Object[]> obtenirReservationsMensuelles(
            @Param("statutAnnule") StatutReservation statutAnnule);


    // 3. Véhicules les plus loués
    @Query("""
        SELECT v.id, v.marque, v.modele, COUNT(c.id)
        FROM Contrat c
        JOIN c.reservation r
        JOIN r.vehicule v
        WHERE r.statut <> :statutAnnule
        GROUP BY v.id, v.marque, v.modele
        ORDER BY COUNT(c.id) DESC
    """)
    List<Object[]> obtenirVehiculesLesPlusLoues(
            @Param("statutAnnule") StatutReservation statutAnnule,
            Pageable pageable);

    // 4. Nombre total de véhicules
    @Query("""
        SELECT COUNT(v.id)
        FROM Vehicule v
    """)
    long compterNombreVehicules();


    // 5. Récupérer les périodes de location des contrats
    @Query("""
        SELECT v.id, c.dateDebut, c.dateFin
        FROM Contrat c
        JOIN c.reservation r
        JOIN r.vehicule v
        WHERE c.statut IN :statuts
          AND r.statut <> :statutAnnule
          AND c.dateDebut <= :dateFin
          AND c.dateFin >= :dateDebut
    """)
    List<Object[]> obtenirPeriodesLocation(
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("statuts") List<StatutContrat> statuts,
            @Param("statutAnnule") StatutReservation statutAnnule
    );

}

