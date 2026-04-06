package LogisticaDoEvandro.dto.invoice;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateInvoiceRequest(
        @NotBlank(message = "Number is required")
        @Schema(example = "INV-2026-0006")
        String number,

        @NotBlank(message = "Customer name is required")
        @Schema(example = "Empresa Delta")
        String customerName,

        @Schema(example = "Consultoria mensal")
        String description,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        @Schema(example = "2500.00")
        BigDecimal amount,

        @NotNull(message = "Due date is required")
        @Schema(example = "2026-04-20")
        LocalDate dueDate
) {
}
