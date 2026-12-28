package ro.utilitybills.weather;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WeatherDailyRequest(
        @NotNull Long houseId,
        @NotNull LocalDate date,
        @NotNull @Digits(integer = 3, fraction = 2) BigDecimal tempAvg,
        @Digits(integer = 3, fraction = 2) BigDecimal tempMin,
        @Digits(integer = 3, fraction = 2) BigDecimal tempMax,
        Boolean forecast
) {
    @AssertTrue(message = "trebuie ca tempMin <= tempAvg <= tempMax")
    public boolean isTemperatureRangeValid() {
        if (tempMin != null && tempMax != null && tempMin.compareTo(tempMax) > 0) {
            return false;
        }
        if (tempMin != null && tempAvg != null && tempMin.compareTo(tempAvg) > 0) {
            return false;
        }
        return tempMax == null || tempAvg == null || tempAvg.compareTo(tempMax) <= 0;
    }
}