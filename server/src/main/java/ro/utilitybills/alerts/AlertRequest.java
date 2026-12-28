package ro.utilitybills.alerts;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AlertRequest(
        @NotNull Long houseId,
        Long meterId,
        @NotNull AlertType type,
        @NotBlank @Size(max = 500) String message
) {
    @AssertTrue(message = "ANOMALY cere meterId, iar BUDGET nu are meterId")
    public boolean isMeterValid() {
        return type == null || (type == AlertType.ANOMALY) == (meterId != null);
    }
}