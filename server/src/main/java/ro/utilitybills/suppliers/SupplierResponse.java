package ro.utilitybills.suppliers;

import java.time.LocalDateTime;

/**
 * DTO pentru datele trimise inapoi clientului (JSON).
 */
public record SupplierResponse(
        Long id,
        String name,
        String website,
        String phone,
        LocalDateTime createdAt
) {
    public static SupplierResponse from(Supplier entity) {
        return new SupplierResponse(
                entity.getId(),
                entity.getName(),
                entity.getWebsite(),
                entity.getPhone(),
                entity.getCreatedAt()
        );
    }
}