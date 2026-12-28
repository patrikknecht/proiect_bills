package ro.utilitybills.predictions;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.NotFoundException;
import ro.utilitybills.meters.Meter;
import ro.utilitybills.meters.MeterRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PredictionService {

    private final PredictionRepository repository;
    private final MeterRepository meterRepository;

    public List<PredictionResponse> findByMeter(Long meterId, PredictionModel model) {
        List<Prediction> predictions = model == null
                ? repository.findByMeterIdOrderByPeriodStart(meterId)
                : repository.findByMeterIdAndModelOrderByPeriodStart(meterId, model);
        return predictions.stream().map(PredictionResponse::from).toList();
    }

    public PredictionResponse findById(Long id) {
        return PredictionResponse.from(getOrThrow(id));
    }

    @Transactional
    public PredictionResponse create(PredictionRequest request) {
        Meter meter = meterRepository.findById(request.meterId())
                .orElseThrow(() -> new NotFoundException(
                        "Contorul " + request.meterId() + " nu exista"));
        Prediction entity = new Prediction();
        entity.setMeter(meter);
        entity.setPeriodStart(request.periodStart());
        entity.setPeriodEnd(request.periodEnd());
        entity.setValue(request.value());
        entity.setLow(request.low());
        entity.setHigh(request.high());
        entity.setModel(request.model());
        return PredictionResponse.from(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Prediction getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Predictia " + id + " nu exista"));
    }
}