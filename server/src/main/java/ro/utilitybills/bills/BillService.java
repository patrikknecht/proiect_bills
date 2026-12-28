package ro.utilitybills.bills;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.ConflictException;
import ro.utilitybills.common.NotFoundException;
import ro.utilitybills.contracts.Contract;
import ro.utilitybills.contracts.ContractRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BillService {

    private final BillRepository repository;
    private final ContractRepository contractRepository;

    public List<BillResponse> findAll(Long contractId) {
        List<Bill> bills = contractId == null
                ? repository.findAll()
                : repository.findByContractIdOrderByPeriodStart(contractId);
        return bills.stream().map(BillResponse::from).toList();
    }

    public BillResponse findById(Long id) {
        return BillResponse.from(getOrThrow(id));
    }

    public BigDecimal totalForHouse(Long houseId, LocalDate from, LocalDate to) {
        BigDecimal total = repository.totalForHouse(houseId, from, to);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional
    public BillResponse create(BillRequest request) {
        Bill entity = new Bill();
        copy(request, entity, 0L);
        return BillResponse.from(repository.save(entity));
    }

    @Transactional
    public BillResponse update(Long id, BillRequest request) {
        Bill entity = getOrThrow(id);
        copy(request, entity, id);
        return BillResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Bill getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Factura " + id + " nu exista"));
    }

    private void copy(BillRequest request, Bill entity, Long excludedId) {
        Contract contract = contractRepository.findById(request.contractId())
                .orElseThrow(() -> new NotFoundException(
                        "Contractul " + request.contractId() + " nu exista"));
        if (repository.existsByContractIdAndPeriodStartAndPeriodEndAndIdNot(
                request.contractId(), request.periodStart(), request.periodEnd(), excludedId)) {
            throw new ConflictException("Exista deja o factura pentru aceasta perioada");
        }
        entity.setContract(contract);
        entity.setPeriodStart(request.periodStart());
        entity.setPeriodEnd(request.periodEnd());
        entity.setConsumption(request.consumption());
        entity.setUnitPrice(request.unitPrice());
        entity.setTaxes(request.taxes() != null ? request.taxes() : BigDecimal.ZERO);
        entity.setTotal(request.total());
        entity.setSource(request.source() != null ? request.source() : BillSource.MANUAL);
    }
}