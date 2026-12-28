package ro.utilitybills.budgets;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BudgetResponse(
        Long id,
        Long houseId,
        LocalDate month,
        BigDecimal amountLimit,
        LocalDateTime createdAt
) {
    public static BudgetResponse from(Budget entity) {
        return new BudgetResponse(
                entity.getId(),
                entity.getHouse().getId(),
                entity.getMonth(),
                entity.getAmountLimit(),
                entity.getCreatedAt()
        );
    }
}