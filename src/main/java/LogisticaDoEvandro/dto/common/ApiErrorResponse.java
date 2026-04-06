package LogisticaDoEvandro.dto.common;

import java.util.List;

public record ApiErrorResponse(
        ErrorBody error,
        List<FieldValidationError> fields
) {
    public record ErrorBody(String code, String message) {
    }

    public record FieldValidationError(String field, String message) {
    }
}
