package tn.fst.location_voitures.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.location_voitures.entity.Utilisateur;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);
}
