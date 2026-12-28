package ro.utilitybills.bills;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BillResponse(
        Long id,
        Long contractId,
        LocalDate periodStart,
        LocalDate periodEnd,
        BigDecimal consumption,
        BigDecimal unitPrice,
        BigDecimal taxes,
        BigDecimal total,
        boolean totalMatches,
        boolean hasFile,
        BillSource source,
        LocalDateTime createdAt
) {
    public static BillResponse from(Bill entity) {
        // consum * pret + taxe trebuie sa dea totalul (toleranta 1 leu)
        BigDecimal computed = entity.getConsumption()
                .multiply(entity.getUnitPrice())
                .add(entity.getTaxes());
        boolean matches = computed.subtract(entity.getTotal()).abs().compareTo(BigDecimal.ONE) <= 0;

        return new BillResponse(
                entity.getId(),
                entity.getContract().getId(),
                entity.getPeriodStart(),
                entity.getPeriodEnd(),
                entity.getConsumption(),
                entity.getUnitPrice(),
                entity.getTaxes(),
                entity.getTotal(),
                matches,
                entity.getFilePath() != null,
                entity.getSource(),
                entity.getCreatedAt()
        );
    }
}