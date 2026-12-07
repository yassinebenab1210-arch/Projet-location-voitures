package tn.fst.location_voitures.repository;

import tn.fst.location_voitures.entity.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    List<Paiement> findByContratId(Long contratId);

    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM Paiement p WHERE p.contrat.id = :contratId")
    BigDecimal sommePaiementsParContrat(@Param("contratId") Long contratId);
}
