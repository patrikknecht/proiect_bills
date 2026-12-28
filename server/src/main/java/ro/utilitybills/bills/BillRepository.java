package ro.utilitybills.bills;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface BillRepository extends JpaRepository<Bill, Long> {
    List<Bill> findByContractIdOrderByPeriodStart(Long contractId);

    boolean existsByContractIdAndPeriodStartAndPeriodEndAndIdNot(
            Long contractId, LocalDate periodStart, LocalDate periodEnd, Long id);

    @Query("""
            SELECT SUM(b.total) FROM Bill b
            WHERE b.contract.house.id = :houseId
              AND b.periodEnd BETWEEN :from AND :to
            """)
    BigDecimal totalForHouse(@Param("houseId") Long houseId,
                             @Param("from") LocalDate from,
                             @Param("to") LocalDate to);
}