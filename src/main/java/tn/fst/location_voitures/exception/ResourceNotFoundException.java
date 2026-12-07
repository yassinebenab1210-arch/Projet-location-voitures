package tn.fst.location_voitures.exception;

// 404 : à garder seulement si E4 ne l'a pas déjà créée
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
