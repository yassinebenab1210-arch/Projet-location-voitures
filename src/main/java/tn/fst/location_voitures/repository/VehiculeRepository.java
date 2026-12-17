package tn.fst.location_voitures.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.fst.location_voitures.entity.Vehicule;
import tn.fst.location_voitures.enums.StatutVehicule;

import java.util.List;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    boolean existsByImmatriculationIgnoreCase(String immatriculation);

    boolean existsByImmatriculationIgnoreCaseAndIdNot(String immatriculation, Long id);

    // recherche par catégorie, marque et/ou statut : un critère vide est ignoré
    @Query("""
            SELECT v FROM Vehicule v
            WHERE (:categorieId IS NULL OR v.categorie.id = :categorieId)
              AND (:marque IS NULL OR LOWER(v.marque) LIKE LOWER(CONCAT('%', :marque, '%')))
              AND (:statut IS NULL OR v.statut = :statut)
            ORDER BY v.marque, v.modele
            """)
    List<Vehicule> rechercher(@Param("categorieId") Long categorieId,
                              @Param("marque") String marque,
                              @Param("statut") StatutVehicule statut);
}
