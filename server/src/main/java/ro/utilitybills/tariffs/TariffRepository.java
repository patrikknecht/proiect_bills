package ro.utilitybills.tariffs;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TariffRepository extends JpaRepository<Tariff, Long> {
    List<Tariff> findByContractIdOrderByValidFromDesc(Long contractId);

    @Query("""
            SELECT t FROM Tariff t
            WHERE t.contract.id = :contractId
              AND t.validFrom <= :date
              AND (t.validTo IS NULL OR t.validTo >= :date)
            ORDER BY t.validFrom DESC
            """)
    List<Tariff> findActive(@Param("contractId") Long contractId, @Param("date") LocalDate date);

    @Query("""
            SELECT COUNT(t) FROM Tariff t
            WHERE t.contract.id = :contractId
              AND t.id <> :excludedId
              AND t.validFrom <= :to
              AND (t.validTo IS NULL OR t.validTo >= :from)
            """)
    long countOverlapping(@Param("contractId") Long contractId,
                          @Param("from") LocalDate from,
                          @Param("to") LocalDate to,
                          @Param("excludedId") Long excludedId);
}