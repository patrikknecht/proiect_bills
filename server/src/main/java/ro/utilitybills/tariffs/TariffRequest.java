package ro.utilitybills.tariffs;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TariffRequest(
        @NotNull Long contractId,
        @NotNull @PositiveOrZero @Digits(integer = 6, fraction = 4) BigDecimal unitPrice,
        @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal fixedFee,
        @PositiveOrZero @Digits(integer = 3, fraction = 2) BigDecimal vat,
        @NotNull LocalDate validFrom,
        LocalDate validTo,
        TariffSource source
) {
    @AssertTrue(message = "validTo nu poate fi inainte de validFrom")
    public boolean isPeriodValid() {
        return validFrom == null || validTo == null || !validTo.isBefore(validFrom);
    }
}