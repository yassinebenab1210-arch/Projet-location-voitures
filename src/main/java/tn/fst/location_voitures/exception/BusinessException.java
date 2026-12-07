package tn.fst.location_voitures.exception;

// 409 : règle de gestion non respectée (voir GlobalExceptionHandler)
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
