package ro.utilitybills.weather;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface WeatherDailyRepository extends JpaRepository<WeatherDaily, Long> {
    List<WeatherDaily> findByHouseIdAndDateBetweenOrderByDate(Long houseId, LocalDate from, LocalDate to);

    boolean existsByHouseIdAndDate(Long houseId, LocalDate date);

    boolean existsByHouseIdAndDateAndIdNot(Long houseId, LocalDate date, Long id);
}