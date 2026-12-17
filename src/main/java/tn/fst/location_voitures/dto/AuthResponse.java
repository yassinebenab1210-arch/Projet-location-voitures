package tn.fst.location_voitures.dto;

import tn.fst.location_voitures.entity.Utilisateur;

public record AuthResponse(String token, Long id, String nom, String email, String role) {

    public static AuthResponse of(String token, Utilisateur u) {
        return new AuthResponse(token, u.getId(), u.getNom(), u.getEmail(), u.getRole().name());
    }
}
