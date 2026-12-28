package ro.utilitybills.tariffs;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.ConflictException;
import ro.utilitybills.common.NotFoundException;
import ro.utilitybills.contracts.Contract;
import ro.utilitybills.contracts.ContractRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TariffService {

    private static final BigDecimal DEFAULT_VAT = new BigDecimal("19.00");

    private final TariffRepository repository;
    private final ContractRepository contractRepository;

    public List<TariffResponse> findByContract(Long contractId) {
        return repository.findByContractIdOrderByValidFromDesc(contractId).stream()
                .map(TariffResponse::from)
                .toList();
    }

    public TariffResponse findActive(Long contractId, LocalDate date) {
        LocalDate day = date != null ? date : LocalDate.now();
        return repository.findActive(contractId, day).stream()
                .findFirst()
                .map(TariffResponse::from)
                .orElseThrow(() -> new NotFoundException("Nu exista tarif activ la " + day));
    }

    public TariffResponse findById(Long id) {
        return TariffResponse.from(getOrThrow(id));
    }

    // cost = (consum * pret + abonament) * (1 + TVA / 100)
    public BigDecimal cost(Long id, BigDecimal consumption) {
        Tariff tariff = getOrThrow(id);
        BigDecimal net = consumption.multiply(tariff.getUnitPrice()).add(tariff.getFixedFee());
        BigDecimal vatFactor = BigDecimal.ONE.add(tariff.getVat().movePointLeft(2));
        return net.multiply(vatFactor).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public TariffResponse create(TariffRequest request) {
        Tariff entity = new Tariff();
        copy(request, entity, 0L);
        return TariffResponse.from(repository.save(entity));
    }

    @Transactional
    public TariffResponse update(Long id, TariffRequest request) {
        Tariff entity = getOrThrow(id);
        copy(request, entity, id);
        return TariffResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Tariff getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tariful " + id + " nu exista"));
    }

    private void copy(TariffRequest request, Tariff entity, Long excludedId) {
        Contract contract = contractRepository.findById(request.contractId())
                .orElseThrow(() -> new NotFoundException(
                        "Contractul " + request.contractId() + " nu exista"));
        LocalDate end = request.validTo() != null ? request.validTo() : LocalDate.of(2100, 1, 1);
        if (repository.countOverlapping(request.contractId(), request.validFrom(), end, excludedId) > 0) {
            throw new ConflictException("Exista deja un tarif pentru aceasta perioada");
        }
        entity.setContract(contract);
        entity.setUnitPrice(request.unitPrice());
        entity.setFixedFee(request.fixedFee() != null ? request.fixedFee() : BigDecimal.ZERO);
        entity.setVat(request.vat() != null ? request.vat() : DEFAULT_VAT);
        entity.setValidFrom(request.validFrom());
        entity.setValidTo(request.validTo());
        entity.setSource(request.source() != null ? request.source() : TariffSource.MANUAL);
    }
}