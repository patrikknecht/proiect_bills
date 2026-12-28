package ro.utilitybills.contracts;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ContractRequest(
        @NotNull Long houseId,
        @NotNull Long supplierId,
        @NotNull Long utilityTypeId,
        @Size(max = 50) String clientCode,
        @NotNull LocalDate startDate,
        LocalDate endDate
) {
    @AssertTrue(message = "endDate nu poate fi inainte de startDate")
    public boolean isPeriodValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }
}