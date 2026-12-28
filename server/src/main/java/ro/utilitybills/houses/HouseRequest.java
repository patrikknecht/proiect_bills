package ro.utilitybills.houses;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record HouseRequest(
        @NotNull Long userId,

        @NotBlank @Size(max = 100) String name,

        @Size(max = 255) String address,

        @NotNull @DecimalMin("-90") @DecimalMax("90")
        @Digits(integer = 2, fraction = 6)
        BigDecimal latitude,

        @NotNull @DecimalMin("-180") @DecimalMax("180")
        @Digits(integer = 3, fraction = 6)
        BigDecimal longitude
) {
}