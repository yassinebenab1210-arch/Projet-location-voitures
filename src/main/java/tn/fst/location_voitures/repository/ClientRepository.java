package tn.fst.location_voitures.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.fst.location_voitures.entity.Client;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByCin(String cin);

    boolean existsByCinAndIdNot(String cin, Long id);

    boolean existsByNumPermis(String numPermis);

    boolean existsByNumPermisAndIdNot(String numPermis, Long id);

    // recherche par nom (ou prénom) et/ou CIN : un critère vide est ignoré
    @Query("""
            SELECT c FROM Client c
            WHERE (:nom IS NULL
                   OR LOWER(c.nom) LIKE LOWER(CONCAT('%', :nom, '%'))
                   OR LOWER(c.prenom) LIKE LOWER(CONCAT('%', :nom, '%')))
              AND (:cin IS NULL OR c.cin = :cin)
            ORDER BY c.nom, c.prenom
            """)
    List<Client> rechercher(@Param("nom") String nom, @Param("cin") String cin);
}
