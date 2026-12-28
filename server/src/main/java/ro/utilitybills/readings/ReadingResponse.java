package ro.utilitybills.readings;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReadingResponse(
        Long id,
        Long meterId,
        LocalDateTime readAt,
        BigDecimal indexValue,
        ReadingSource source,
        LocalDateTime createdAt
) {
    public static ReadingResponse from(Reading entity) {
        return new ReadingResponse(
                entity.getId(),
                entity.getMeter().getId(),
                entity.getReadAt(),
                entity.getIndexValue(),
                entity.getSource(),
                entity.getCreatedAt()
        );
    }
}