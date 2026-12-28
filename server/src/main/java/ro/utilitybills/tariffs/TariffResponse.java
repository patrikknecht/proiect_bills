package ro.utilitybills.tariffs;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TariffResponse(
        Long id,
        Long contractId,
        BigDecimal unitPrice,
        BigDecimal fixedFee,
        BigDecimal vat,
        LocalDate validFrom,
        LocalDate validTo,
        TariffSource source,
        LocalDateTime createdAt
) {
    public static TariffResponse from(Tariff entity) {
        return new TariffResponse(
                entity.getId(),
                entity.getContract().getId(),
                entity.getUnitPrice(),
                entity.getFixedFee(),
                entity.getVat(),
                entity.getValidFrom(),
                entity.getValidTo(),
                entity.getSource(),
                entity.getCreatedAt()
        );
    }
}