package ro.utilitybills.meters;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meters")
@RequiredArgsConstructor
public class MeterController {

    private final MeterService service;

    @GetMapping
    public List<MeterResponse> findAll(@RequestParam(required = false) Long houseId) {
        return service.findAll(houseId);
    }

    @GetMapping("/{id}")
    public MeterResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MeterResponse create(@Valid @RequestBody MeterRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public MeterResponse update(@PathVariable Long id,
                                @Valid @RequestBody MeterRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}