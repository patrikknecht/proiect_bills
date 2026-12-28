package ro.utilitybills.alerts;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.ConflictException;
import ro.utilitybills.common.NotFoundException;
import ro.utilitybills.houses.House;
import ro.utilitybills.houses.HouseRepository;
import ro.utilitybills.meters.Meter;
import ro.utilitybills.meters.MeterRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AlertService {

    private final AlertRepository repository;
    private final HouseRepository houseRepository;
    private final MeterRepository meterRepository;

    public List<AlertResponse> findByHouse(Long houseId, boolean unreadOnly) {
        List<Alert> alerts = unreadOnly
                ? repository.findByHouseIdAndReadFalseOrderByCreatedAtDesc(houseId)
                : repository.findByHouseIdOrderByCreatedAtDesc(houseId);
        return alerts.stream().map(AlertResponse::from).toList();
    }

    public AlertResponse findById(Long id) {
        return AlertResponse.from(getOrThrow(id));
    }

    @Transactional
    public AlertResponse create(AlertRequest request) {
        House house = houseRepository.findById(request.houseId())
                .orElseThrow(() -> new NotFoundException("Casa " + request.houseId() + " nu exista"));

        Meter meter = null;
        if (request.meterId() != null) {
            meter = meterRepository.findById(request.meterId())
                    .orElseThrow(() -> new NotFoundException(
                            "Contorul " + request.meterId() + " nu exista"));
            if (!meter.getHouse().getId().equals(house.getId())) {
                throw new ConflictException("Contorul nu apartine acestei case");
            }
        }

        Alert entity = new Alert();
        entity.setHouse(house);
        entity.setMeter(meter);
        entity.setType(request.type());
        entity.setMessage(request.message());
        return AlertResponse.from(repository.save(entity));
    }

    @Transactional
    public AlertResponse markAsRead(Long id) {
        Alert entity = getOrThrow(id);
        entity.setRead(true);
        return AlertResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Alert getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Alerta " + id + " nu exista"));
    }
}