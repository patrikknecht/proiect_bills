package ro.utilitybills.utility;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoint-uri REST:
 *   GET    /api/utility-types        -> lista
 *   GET    /api/utility-types/{id}   -> unul singur
 *   POST   /api/utility-types        -> creare      (201 Created)
 *   PUT    /api/utility-types/{id}   -> modificare
 *   DELETE /api/utility-types/{id}   -> stergere    (204 No Content)
 */
@RestController
@RequestMapping("/api/utility-types")
@RequiredArgsConstructor
public class UtilityTypeController {

    private final UtilityTypeService service;

    @GetMapping
    public List<UtilityTypeResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public UtilityTypeResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilityTypeResponse create(@Valid @RequestBody UtilityTypeRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public UtilityTypeResponse update(@PathVariable Long id,
                                      @Valid @RequestBody UtilityTypeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
