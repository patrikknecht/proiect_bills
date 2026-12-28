package ro.utilitybills.contracts;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.NotFoundException;
import ro.utilitybills.houses.House;
import ro.utilitybills.houses.HouseRepository;
import ro.utilitybills.suppliers.Supplier;
import ro.utilitybills.suppliers.SupplierRepository;
import ro.utilitybills.utility.UtilityTypeRepository;
import ro.utilitybills.utility.UtilityType;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContractService {

    private final ContractRepository repository;
    private final HouseRepository houseRepository;
    private final SupplierRepository supplierRepository;
    private final UtilityTypeRepository utilityTypeRepository;

    public List<ContractResponse> findAll(Long houseId) {
        List<Contract> contracts = houseId == null
                ? repository.findAll()
                : repository.findByHouseId(houseId);
        return contracts.stream().map(ContractResponse::from).toList();
    }

    public List<ContractResponse> findActive(Long houseId, LocalDate date) {
        LocalDate day = date != null ? date : LocalDate.now();
        return repository.findActive(houseId, day).stream()
                .map(ContractResponse::from)
                .toList();
    }

    public ContractResponse findById(Long id) {
        return ContractResponse.from(getOrThrow(id));
    }

    @Transactional
    public ContractResponse create(ContractRequest request) {
        Contract entity = new Contract();
        copy(request, entity);
        return ContractResponse.from(repository.save(entity));
    }

    @Transactional
    public ContractResponse update(Long id, ContractRequest request) {
        Contract entity = getOrThrow(id);
        copy(request, entity);
        return ContractResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Contract getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Contractul " + id + " nu exista"));
    }

    private void copy(ContractRequest request, Contract entity) {
        House house = houseRepository.findById(request.houseId())
                .orElseThrow(() -> new NotFoundException("Casa " + request.houseId() + " nu exista"));
        Supplier supplier = supplierRepository.findById(request.supplierId())
                .orElseThrow(() -> new NotFoundException(
                        "Furnizorul " + request.supplierId() + " nu exista"));
        UtilityType utilityType = utilityTypeRepository.findById(request.utilityTypeId())
                .orElseThrow(() -> new NotFoundException(
                        "Tipul de utilitate " + request.utilityTypeId() + " nu exista"));
        entity.setHouse(house);
        entity.setSupplier(supplier);
        entity.setUtilityType(utilityType);
        entity.setClientCode(request.clientCode());
        entity.setStartDate(request.startDate());
        entity.setEndDate(request.endDate());
    }
}