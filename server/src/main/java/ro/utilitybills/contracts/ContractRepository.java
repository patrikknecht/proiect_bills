package ro.utilitybills.contracts;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ContractRepository extends JpaRepository<Contract, Long> {
    List<Contract> findByHouseId(Long houseId);

    @Query("""
            SELECT c FROM Contract c
            WHERE c.house.id = :houseId
              AND c.startDate <= :date
              AND (c.endDate IS NULL OR c.endDate >= :date)
            """)
    List<Contract> findActive(@Param("houseId") Long houseId, @Param("date") LocalDate date);
}