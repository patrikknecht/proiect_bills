package ro.utilitybills.meters;

import java.time.LocalDateTime;

public record MeterResponse(
        Long id,
        Long houseId,
        Long utilityTypeId,
        String name,
        MeterMode mode,
        String serialNumber,
        LocalDateTime createdAt
) {
    public static MeterResponse from(Meter entity) {
        return new MeterResponse(
                entity.getId(),
                entity.getHouse().getId(),
                entity.getUtilityType().getId(),
                entity.getName(),
                entity.getMode(),
                entity.getSerialNumber(),
                entity.getCreatedAt()
        );
    }
}