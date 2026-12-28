package ro.utilitybills.meters;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MeterRequest(
        @NotNull Long houseId,
        @NotNull Long utilityTypeId,
        @NotBlank @Size(max = 100) String name,
        @NotNull MeterMode mode,
        @Size(max = 50) String serialNumber
) {
}