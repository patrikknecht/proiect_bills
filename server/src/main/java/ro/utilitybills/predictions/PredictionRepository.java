package ro.utilitybills.predictions;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {
    List<Prediction> findByMeterIdOrderByPeriodStart(Long meterId);

    List<Prediction> findByMeterIdAndModelOrderByPeriodStart(Long meterId, PredictionModel model);
}