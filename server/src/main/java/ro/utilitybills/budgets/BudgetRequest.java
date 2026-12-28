package ro.utilitybills.budgets;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetRequest(
        @NotNull Long houseId,
        @NotNull LocalDate month,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal amountLimit
) {
}