package ro.utilitybills.utility;

import java.time.LocalDateTime;

/**
 * DTO pentru datele trimise inapoi clientului (JSON).
 */
public record UtilityTypeResponse(
        Long id,
        String code,
        String name,
        String unit,
        LocalDateTime createdAt
) {
    public static UtilityTypeResponse from(UtilityType entity) {
        return new UtilityTypeResponse(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getUnit(),
                entity.getCreatedAt()
        );
    }
}
