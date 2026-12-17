package tn.fst.location_voitures.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.fst.location_voitures.entity.Utilisateur;
import tn.fst.location_voitures.enums.Role;
import tn.fst.location_voitures.repository.UtilisateurRepository;

// crée deux comptes de démonstration au premier démarrage
@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UtilisateurRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        repository.save(new Utilisateur(null, "Administrateur", "admin@rentcar.tn", passwordEncoder.encode("admin123"), Role.ADMIN));
        repository.save(new Utilisateur(null, "Agent d'accueil", "agent@rentcar.tn", passwordEncoder.encode("agent123"), Role.AGENT));
        log.info("Comptes créés : admin@rentcar.tn / admin123 et agent@rentcar.tn / agent123");
    }
}
