package LogisticaDoEvandro.dto.invoice;

import LogisticaDoEvandro.entity.InvoiceStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateInvoiceStatusRequest(
        @NotNull(message = "Status is required")
        InvoiceStatus status
) {
}
