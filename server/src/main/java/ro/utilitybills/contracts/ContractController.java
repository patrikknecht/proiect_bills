package ro.utilitybills.contracts;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService service;

    @GetMapping
    public List<ContractResponse> findAll(@RequestParam(required = false) Long houseId) {
        return service.findAll(houseId);
    }

    @GetMapping("/active")
    public List<ContractResponse> findActive(
            @RequestParam Long houseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.findActive(houseId, date);
    }

    @GetMapping("/{id}")
    public ContractResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContractResponse create(@Valid @RequestBody ContractRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ContractResponse update(@PathVariable Long id,
                                   @Valid @RequestBody ContractRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}