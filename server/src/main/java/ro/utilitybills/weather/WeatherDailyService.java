package ro.utilitybills.weather;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.ConflictException;
import ro.utilitybills.common.NotFoundException;
import ro.utilitybills.houses.House;
import ro.utilitybills.houses.HouseRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WeatherDailyService {

    private final WeatherDailyRepository repository;
    private final HouseRepository houseRepository;

    public List<WeatherDailyResponse> findByHouse(Long houseId, LocalDate from, LocalDate to) {
        LocalDate start = from != null ? from : LocalDate.of(2000, 1, 1);
        LocalDate end = to != null ? to : LocalDate.of(2100, 1, 1);
        return repository.findByHouseIdAndDateBetweenOrderByDate(houseId, start, end).stream()
                .map(WeatherDailyResponse::from)
                .toList();
    }

    public WeatherDailyResponse findById(Long id) {
        return WeatherDailyResponse.from(getOrThrow(id));
    }

    @Transactional
    public WeatherDailyResponse create(WeatherDailyRequest request) {
        if (repository.existsByHouseIdAndDate(request.houseId(), request.date())) {
            throw new ConflictException("Exista deja vremea pentru data " + request.date());
        }
        WeatherDaily entity = new WeatherDaily();
        copy(request, entity);
        return WeatherDailyResponse.from(repository.save(entity));
    }

    @Transactional
    public WeatherDailyResponse update(Long id, WeatherDailyRequest request) {
        WeatherDaily entity = getOrThrow(id);
        if (repository.existsByHouseIdAndDateAndIdNot(request.houseId(), request.date(), id)) {
            throw new ConflictException("Exista deja vremea pentru data " + request.date());
        }
        copy(request, entity);
        repository.flush();   // ca updatedAt sa fie cel nou in raspuns
        return WeatherDailyResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private WeatherDaily getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Inregistrarea meteo " + id + " nu exista"));
    }

    private void copy(WeatherDailyRequest request, WeatherDaily entity) {
        House house = houseRepository.findById(request.houseId())
                .orElseThrow(() -> new NotFoundException("Casa " + request.houseId() + " nu exista"));
        entity.setHouse(house);
        entity.setDate(request.date());
        entity.setTempAvg(request.tempAvg());
        entity.setTempMin(request.tempMin());
        entity.setTempMax(request.tempMax());
        entity.setForecast(Boolean.TRUE.equals(request.forecast()));
    }
}