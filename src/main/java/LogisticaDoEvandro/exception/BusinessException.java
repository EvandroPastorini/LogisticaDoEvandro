package LogisticaDoEvandro.exception;

public class BusinessException extends ApiException {

    public BusinessException(String code, String message) {
        super(code, message);
    }
}
