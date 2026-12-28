package ro.utilitybills.weather;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record WeatherDailyResponse(
        Long id,
        Long houseId,
        LocalDate date,
        BigDecimal tempAvg,
        BigDecimal tempMin,
        BigDecimal tempMax,
        boolean forecast,
        LocalDateTime updatedAt
) {
    public static WeatherDailyResponse from(WeatherDaily entity) {
        return new WeatherDailyResponse(
                entity.getId(),
                entity.getHouse().getId(),
                entity.getDate(),
                entity.getTempAvg(),
                entity.getTempMin(),
                entity.getTempMax(),
                entity.isForecast(),
                entity.getUpdatedAt()
        );
    }
}