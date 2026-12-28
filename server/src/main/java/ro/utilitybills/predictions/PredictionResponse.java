package ro.utilitybills.predictions;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PredictionResponse(
        Long id,
        Long meterId,
        LocalDate periodStart,
        LocalDate periodEnd,
        BigDecimal value,
        BigDecimal low,
        BigDecimal high,
        PredictionModel model,
        LocalDateTime createdAt
) {
    public static PredictionResponse from(Prediction entity) {
        return new PredictionResponse(
                entity.getId(),
                entity.getMeter().getId(),
                entity.getPeriodStart(),
                entity.getPeriodEnd(),
                entity.getValue(),
                entity.getLow(),
                entity.getHigh(),
                entity.getModel(),
                entity.getCreatedAt()
        );
    }
}