package ro.utilitybills.meters;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.NotFoundException;
import ro.utilitybills.houses.House;
import ro.utilitybills.houses.HouseRepository;
import ro.utilitybills.utility.UtilityType;
import ro.utilitybills.utility.UtilityTypeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MeterService {

    private final MeterRepository repository;
    private final HouseRepository houseRepository;
    private final UtilityTypeRepository utilityTypeRepository;

    public List<MeterResponse> findAll(Long houseId) {
        List<Meter> meters = houseId == null
                ? repository.findAll()
                : repository.findByHouseId(houseId);
        return meters.stream().map(MeterResponse::from).toList();
    }

    public MeterResponse findById(Long id) {
        return MeterResponse.from(getOrThrow(id));
    }

    @Transactional
    public MeterResponse create(MeterRequest request) {
        Meter entity = new Meter();
        copy(request, entity);
        return MeterResponse.from(repository.save(entity));
    }

    @Transactional
    public MeterResponse update(Long id, MeterRequest request) {
        Meter entity = getOrThrow(id);
        copy(request, entity);
        return MeterResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Meter getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Contorul " + id + " nu exista"));
    }

    private void copy(MeterRequest request, Meter entity) {
        House house = houseRepository.findById(request.houseId())
                .orElseThrow(() -> new NotFoundException("Casa " + request.houseId() + " nu exista"));
        UtilityType utilityType = utilityTypeRepository.findById(request.utilityTypeId())
                .orElseThrow(() -> new NotFoundException(
                        "Tipul de utilitate " + request.utilityTypeId() + " nu exista"));
        entity.setHouse(house);
        entity.setUtilityType(utilityType);
        entity.setName(request.name());
        entity.setMode(request.mode());
        entity.setSerialNumber(request.serialNumber());
    }
}