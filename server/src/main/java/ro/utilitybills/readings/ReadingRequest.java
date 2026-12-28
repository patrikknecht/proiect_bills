package ro.utilitybills.readings;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReadingRequest(
        @NotNull Long meterId,
        @NotNull @PastOrPresent LocalDateTime readAt,
        @NotNull @PositiveOrZero @Digits(integer = 9, fraction = 3) BigDecimal indexValue,
        ReadingSource source          // daca lipseste: MANUAL
) {
}