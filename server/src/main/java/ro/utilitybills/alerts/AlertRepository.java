package ro.utilitybills.alerts;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByHouseIdOrderByCreatedAtDesc(Long houseId);

    List<Alert> findByHouseIdAndReadFalseOrderByCreatedAtDesc(Long houseId);
}