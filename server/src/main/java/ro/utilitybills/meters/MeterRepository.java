package ro.utilitybills.meters;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeterRepository extends JpaRepository<Meter, Long> {
    List<Meter> findByHouseId(Long houseId);
}