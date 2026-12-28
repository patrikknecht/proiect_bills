package ro.utilitybills.alerts;

import java.time.LocalDateTime;

public record AlertResponse(
        Long id,
        Long houseId,
        Long meterId,
        AlertType type,
        String message,
        boolean read,
        LocalDateTime createdAt
) {
    public static AlertResponse from(Alert entity) {
        return new AlertResponse(
                entity.getId(),
                entity.getHouse().getId(),
                entity.getMeter() == null ? null : entity.getMeter().getId(),
                entity.getType(),
                entity.getMessage(),
                entity.isRead(),
                entity.getCreatedAt()
        );
    }
}