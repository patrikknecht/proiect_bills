package ro.utilitybills.budgets;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.ConflictException;
import ro.utilitybills.common.NotFoundException;
import ro.utilitybills.houses.House;
import ro.utilitybills.houses.HouseRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BudgetService {

    private final BudgetRepository repository;
    private final HouseRepository houseRepository;

    public List<BudgetResponse> findAll(Long houseId) {
        List<Budget> budgets = houseId == null
                ? repository.findAll()
                : repository.findByHouseIdOrderByMonthDesc(houseId);
        return budgets.stream().map(BudgetResponse::from).toList();
    }

    public BudgetResponse findById(Long id) {
        return BudgetResponse.from(getOrThrow(id));
    }

    @Transactional
    public BudgetResponse create(BudgetRequest request) {
        LocalDate month = request.month().withDayOfMonth(1);
        if (repository.existsByHouseIdAndMonth(request.houseId(), month)) {
            throw new ConflictException("Exista deja un buget pentru luna " + month);
        }
        Budget entity = new Budget();
        copy(request, entity);
        return BudgetResponse.from(repository.save(entity));
    }

    @Transactional
    public BudgetResponse update(Long id, BudgetRequest request) {
        Budget entity = getOrThrow(id);
        LocalDate month = request.month().withDayOfMonth(1);
        if (repository.existsByHouseIdAndMonthAndIdNot(request.houseId(), month, id)) {
            throw new ConflictException("Exista deja un buget pentru luna " + month);
        }
        copy(request, entity);
        return BudgetResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Budget getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Bugetul " + id + " nu exista"));
    }

    private void copy(BudgetRequest request, Budget entity) {
        House house = houseRepository.findById(request.houseId())
                .orElseThrow(() -> new NotFoundException("Casa " + request.houseId() + " nu exista"));
        entity.setHouse(house);
        entity.setMonth(request.month().withDayOfMonth(1));   // baza de date cere ziua 1
        entity.setAmountLimit(request.amountLimit());
    }
}