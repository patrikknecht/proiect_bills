package ro.utilitybills.contracts;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ContractResponse(
        Long id,
        Long houseId,
        Long supplierId,
        Long utilityTypeId,
        String clientCode,
        LocalDate startDate,
        LocalDate endDate,
        LocalDateTime createdAt
) {
    public static ContractResponse from(Contract entity) {
        return new ContractResponse(
                entity.getId(),
                entity.getHouse().getId(),
                entity.getSupplier().getId(),
                entity.getUtilityType().getId(),
                entity.getClientCode(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getCreatedAt()
        );
    }
}