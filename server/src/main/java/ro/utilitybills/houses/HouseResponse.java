package ro.utilitybills.houses;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record HouseResponse(
        Long id,
        Long userId,
        String name,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        LocalDateTime createdAt
) {
    public static HouseResponse from(House entity) {
        return new HouseResponse(
                entity.getId(),
                entity.getUser().getId(),
                entity.getName(),
                entity.getAddress(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getCreatedAt()
        );
    }
}