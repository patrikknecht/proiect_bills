package ro.utilitybills.budgets;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByHouseIdOrderByMonthDesc(Long houseId);

    boolean existsByHouseIdAndMonth(Long houseId, LocalDate month);

    boolean existsByHouseIdAndMonthAndIdNot(Long houseId, LocalDate month, Long id);
}