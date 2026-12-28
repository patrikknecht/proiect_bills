package ro.utilitybills.predictions;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PredictionRequest(
        @NotNull Long meterId,
        @NotNull LocalDate periodStart,
        @NotNull LocalDate periodEnd,
        @NotNull @PositiveOrZero @Digits(integer = 9, fraction = 3) BigDecimal value,
        @NotNull @PositiveOrZero @Digits(integer = 9, fraction = 3) BigDecimal low,
        @NotNull @PositiveOrZero @Digits(integer = 9, fraction = 3) BigDecimal high,
        @NotNull PredictionModel model
) {
    @AssertTrue(message = "periodEnd nu poate fi inainte de periodStart")
    public boolean isPeriodValid() {
        return periodStart == null || periodEnd == null || !periodEnd.isBefore(periodStart);
    }

    @AssertTrue(message = "trebuie ca low <= value <= high")
    public boolean isIntervalValid() {
        return value == null || low == null || high == null
                || (low.compareTo(value) <= 0 && value.compareTo(high) <= 0);
    }
}