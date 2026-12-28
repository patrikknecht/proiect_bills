package ro.utilitybills.tariffs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tariffs")
@RequiredArgsConstructor
public class TariffController {

    private final TariffService service;

    @GetMapping
    public List<TariffResponse> findByContract(@RequestParam Long contractId) {
        return service.findByContract(contractId);
    }

    @GetMapping("/active")
    public TariffResponse findActive(
            @RequestParam Long contractId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.findActive(contractId, date);
    }

    @GetMapping("/{id}")
    public TariffResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/cost")
    public BigDecimal cost(@PathVariable Long id,
                           @RequestParam @PositiveOrZero BigDecimal consumption) {
        return service.cost(id, consumption);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TariffResponse create(@Valid @RequestBody TariffRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public TariffResponse update(@PathVariable Long id,
                                 @Valid @RequestBody TariffRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}