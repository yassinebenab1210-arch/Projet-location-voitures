package tn.fst.location_voitures.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import tn.fst.location_voitures.dto.AuthResponse;
import tn.fst.location_voitures.dto.LoginRequest;
import tn.fst.location_voitures.exception.ResourceNotFoundException;
import tn.fst.location_voitures.repository.UtilisateurRepository;
import tn.fst.location_voitures.security.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UtilisateurRepository repository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        return repository.findByEmail(request.email().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(request.motDePasse(), u.getMotDePasse()))
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(AuthResponse.of(jwtService.generer(u), u)))
                // même message dans les deux cas : on ne révèle pas si l'email existe
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect")));
    }

    // utilisateur actuellement connecté (vérifie que le jeton est encore valide)
    @GetMapping("/me")
    public AuthResponse me(Authentication authentication) {
        return repository.findByEmail(authentication.getName())
                .map(u -> AuthResponse.of(null, u))
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
    }
}
