package ro.utilitybills.weather;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherDailyController {

    private final WeatherDailyService service;

    @GetMapping
    public List<WeatherDailyResponse> findByHouse(
            @RequestParam Long houseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.findByHouse(houseId, from, to);
    }

    @GetMapping("/{id}")
    public WeatherDailyResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WeatherDailyResponse create(@Valid @RequestBody WeatherDailyRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public WeatherDailyResponse update(@PathVariable Long id,
                                       @Valid @RequestBody WeatherDailyRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}