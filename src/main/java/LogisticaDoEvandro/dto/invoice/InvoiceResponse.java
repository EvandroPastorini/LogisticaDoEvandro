package LogisticaDoEvandro.dto.invoice;

import LogisticaDoEvandro.entity.InvoiceStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record InvoiceResponse(
        Long id,
        String number,
        String customerName,
        String description,
        BigDecimal amount,
        LocalDate dueDate,
        InvoiceStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
