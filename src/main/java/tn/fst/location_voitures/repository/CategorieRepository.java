package tn.fst.location_voitures.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.location_voitures.entity.Categorie;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    boolean existsByLibelleIgnoreCase(String libelle);

    boolean existsByLibelleIgnoreCaseAndIdNot(String libelle, Long id);
}