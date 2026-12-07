package tn.fst.location_voitures.exception;

// 409 : règle de gestion non respectée (à mapper dans le @ControllerAdvice de E4)
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
