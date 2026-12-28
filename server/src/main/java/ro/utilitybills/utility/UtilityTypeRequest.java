package ro.utilitybills.utility;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO pentru datele primite de la client (POST / PUT).
 * Nu expunem entitatea direct: clientul nu are voie sa trimita id sau createdAt.
 */
public record UtilityTypeRequest(

        @NotBlank
        @Size(max = 20)
        @Pattern(regexp = "[A-Z_]+", message = "doar litere mari si _, ex. ELECTRICITY")
        String code,

        @NotBlank
        @Size(max = 100)
        String name,

        @NotBlank
        @Size(max = 10)
        String unit
) {
}
