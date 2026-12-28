package ro.utilitybills.readings;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReadingRepository extends JpaRepository<Reading, Long> {

    List<Reading> findByMeterIdAndReadAtBetweenOrderByReadAt(
            Long meterId, LocalDateTime from, LocalDateTime to);

    boolean existsByMeterIdAndReadAtAndIdNot(Long meterId, LocalDateTime readAt, Long id);

    // citirea dinainte
    Optional<Reading> findFirstByMeterIdAndReadAtBeforeAndIdNotOrderByReadAtDesc(
            Long meterId, LocalDateTime readAt, Long id);

    // citirea de dupa
    Optional<Reading> findFirstByMeterIdAndReadAtAfterAndIdNotOrderByReadAt(
            Long meterId, LocalDateTime readAt, Long id);

    @Query("""
            SELECT MAX(r.indexValue) - MIN(r.indexValue) FROM Reading r
            WHERE r.meter.id = :meterId AND r.readAt BETWEEN :from AND :to
            """)
    BigDecimal consumptionBetween(@Param("meterId") Long meterId,
                                  @Param("from") LocalDateTime from,
                                  @Param("to") LocalDateTime to);
}