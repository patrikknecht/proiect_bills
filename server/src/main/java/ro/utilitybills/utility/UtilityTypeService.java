package ro.utilitybills.utility;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.ConflictException;
import ro.utilitybills.common.NotFoundException;

import java.util.List;

/**
 * Logica de business. Controllerul doar primeste cererea si o paseaza aici.
 * @RequiredArgsConstructor (Lombok) genereaza constructorul pentru campurile final
 * -> Spring injecteaza repository-ul prin constructor.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UtilityTypeService {

    private final UtilityTypeRepository repository;

    public List<UtilityTypeResponse> findAll() {
        return repository.findAll().stream()
                .map(UtilityTypeResponse::from)
                .toList();
    }

    public UtilityTypeResponse findById(Long id) {
        return UtilityTypeResponse.from(getOrThrow(id));
    }

    @Transactional
    public UtilityTypeResponse create(UtilityTypeRequest request) {
        if (repository.existsByCode(request.code())) {
            throw new ConflictException("Exista deja un tip de utilitate cu codul " + request.code());
        }
        UtilityType entity = new UtilityType();
        copy(request, entity);
        return UtilityTypeResponse.from(repository.save(entity));
    }

    @Transactional
    public UtilityTypeResponse update(Long id, UtilityTypeRequest request) {
        UtilityType entity = getOrThrow(id);
        if (repository.existsByCodeAndIdNot(request.code(), id)) {
            throw new ConflictException("Exista deja un tip de utilitate cu codul " + request.code());
        }
        copy(request, entity);
        // nu e nevoie de save(): entitatea e "managed", modificarile se scriu la commit
        return UtilityTypeResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        UtilityType entity = getOrThrow(id);
        // Daca e folosit de meters/contracts, MySQL refuza stergerea (FK fara CASCADE)
        // -> GlobalExceptionHandler transforma eroarea in 409 Conflict.
        repository.delete(entity);
        repository.flush();
    }

    private UtilityType getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tipul de utilitate " + id + " nu exista"));
    }

    private static void copy(UtilityTypeRequest request, UtilityType entity) {
        entity.setCode(request.code());
        entity.setName(request.name());
        entity.setUnit(request.unit());
    }
}
