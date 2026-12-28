package ro.utilitybills.readings;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ConsumptionResponse(
        Long meterId,
        LocalDate from,
        LocalDate to,
        BigDecimal consumption
) {
}