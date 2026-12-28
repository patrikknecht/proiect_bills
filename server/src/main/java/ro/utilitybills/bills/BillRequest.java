package ro.utilitybills.bills;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BillRequest(
        @NotNull Long contractId,
        @NotNull LocalDate periodStart,
        @NotNull LocalDate periodEnd,
        @NotNull @PositiveOrZero @Digits(integer = 9, fraction = 3) BigDecimal consumption,
        @NotNull @PositiveOrZero @Digits(integer = 6, fraction = 4) BigDecimal unitPrice,
        @Digits(integer = 8, fraction = 2) BigDecimal taxes,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal total,
        BillSource source
) {
    @AssertTrue(message = "periodEnd nu poate fi inainte de periodStart")
    public boolean isPeriodValid() {
        return periodStart == null || periodEnd == null || !periodEnd.isBefore(periodStart);
    }
}