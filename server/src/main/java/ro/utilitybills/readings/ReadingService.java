package ro.utilitybills.readings;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.ConflictException;
import ro.utilitybills.common.NotFoundException;
import ro.utilitybills.meters.Meter;
import ro.utilitybills.meters.MeterRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReadingService {

    private final ReadingRepository repository;
    private final MeterRepository meterRepository;

    public List<ReadingResponse> findByMeter(Long meterId, LocalDate from, LocalDate to) {
        return repository.findByMeterIdAndReadAtBetweenOrderByReadAt(meterId, start(from), end(to))
                .stream()
                .map(ReadingResponse::from)
                .toList();
    }

    public ConsumptionResponse consumption(Long meterId, LocalDate from, LocalDate to) {
        BigDecimal value = repository.consumptionBetween(meterId, start(from), end(to));
        return new ConsumptionResponse(meterId, from, to, value != null ? value : BigDecimal.ZERO);
    }

    public ReadingResponse findById(Long id) {
        return ReadingResponse.from(getOrThrow(id));
    }

    @Transactional
    public ReadingResponse create(ReadingRequest request) {
        Reading entity = new Reading();
        copy(request, entity, 0L);   // 0 = nu excludem nicio citire
        return ReadingResponse.from(repository.save(entity));
    }

    @Transactional
    public ReadingResponse update(Long id, ReadingRequest request) {
        Reading entity = getOrThrow(id);
        copy(request, entity, id);
        return ReadingResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Reading getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Citirea " + id + " nu exista"));
    }

    private void copy(ReadingRequest request, Reading entity, Long excludedId) {
        Meter meter = meterRepository.findById(request.meterId())
                .orElseThrow(() -> new NotFoundException(
                        "Contorul " + request.meterId() + " nu exista"));
        LocalDateTime readAt = request.readAt().truncatedTo(ChronoUnit.SECONDS);
        validate(request.meterId(), readAt, request.indexValue(), excludedId);

        entity.setMeter(meter);
        entity.setReadAt(readAt);
        entity.setIndexValue(request.indexValue());
        entity.setSource(request.source() != null ? request.source() : ReadingSource.MANUAL);
    }

    private void validate(Long meterId, LocalDateTime readAt, BigDecimal index, Long excludedId) {
        if (repository.existsByMeterIdAndReadAtAndIdNot(meterId, readAt, excludedId)) {
            throw new ConflictException("Exista deja o citire la " + readAt);
        }
        repository.findFirstByMeterIdAndReadAtBeforeAndIdNotOrderByReadAtDesc(meterId, readAt, excludedId)
                .filter(previous -> index.compareTo(previous.getIndexValue()) < 0)
                .ifPresent(previous -> {
                    throw new ConflictException("Indexul nu poate fi mai mic decat cel anterior: "
                            + previous.getIndexValue());
                });
        repository.findFirstByMeterIdAndReadAtAfterAndIdNotOrderByReadAt(meterId, readAt, excludedId)
                .filter(next -> index.compareTo(next.getIndexValue()) > 0)
                .ifPresent(next -> {
                    throw new ConflictException("Indexul nu poate fi mai mare decat cel urmator: "
                            + next.getIndexValue());
                });
    }

    private LocalDateTime start(LocalDate from) {
        return from != null ? from.atStartOfDay() : LocalDate.of(2000, 1, 1).atStartOfDay();
    }

    private LocalDateTime end(LocalDate to) {
        return to != null ? to.atTime(23, 59, 59) : LocalDate.of(2100, 1, 1).atStartOfDay();
    }
}