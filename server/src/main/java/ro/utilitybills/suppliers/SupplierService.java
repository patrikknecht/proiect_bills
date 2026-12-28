package ro.utilitybills.suppliers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.ConflictException;
import ro.utilitybills.common.NotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierService {

    private final SupplierRepository repository;

    public List<SupplierResponse> findAll() {
        return repository.findAll().stream()
                .map(SupplierResponse::from)
                .toList();
    }

    public SupplierResponse findById(Long id) {
        return SupplierResponse.from(getOrThrow(id));
    }

    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        if (repository.existsByName(request.name())) {
            throw new ConflictException("Exista deja un furnizor cu numele " + request.name());
        }
        Supplier entity = new Supplier();
        copy(request, entity);
        return SupplierResponse.from(repository.save(entity));
    }

    @Transactional
    public SupplierResponse update(Long id, SupplierRequest request) {
        Supplier entity = getOrThrow(id);
        if (repository.existsByNameAndIdNot(request.name(), id)) {
            throw new ConflictException("Exista deja furnizorul " + request.name());
        }
        copy(request, entity);
        return SupplierResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
        repository.flush();
    }

    private Supplier getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Furnizorul " + id + " nu exista"));
    }

    private static void copy(SupplierRequest request, Supplier entity) {
        entity.setName(request.name());
        entity.setWebsite(request.website());
        entity.setPhone(request.phone());
    }
}