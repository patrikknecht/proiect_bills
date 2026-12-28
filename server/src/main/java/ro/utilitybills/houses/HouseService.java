package ro.utilitybills.houses;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.NotFoundException;
import ro.utilitybills.users.User;
import ro.utilitybills.users.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HouseService {

    private final HouseRepository repository;
    private final UserRepository userRepository;

    public List<HouseResponse> findAll(Long userId) {
        List<House> houses = userId == null
                ? repository.findAll()
                : repository.findByUserId(userId);
        return houses.stream().map(HouseResponse::from).toList();
    }

    public HouseResponse findById(Long id) {
        return HouseResponse.from(getOrThrow(id));
    }

    @Transactional
    public HouseResponse create(HouseRequest request) {
        House entity = new House();
        copy(request, entity);
        return HouseResponse.from(repository.save(entity));
    }

    @Transactional
    public HouseResponse update(Long id, HouseRequest request) {
        House entity = getOrThrow(id);
        copy(request, entity);
        return HouseResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private House getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Casa " + id + " nu exista"));
    }

    private void copy(HouseRequest request, House entity) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException(
                        "Utilizatorul " + request.userId() + " nu exista"));
        entity.setUser(user);
        entity.setName(request.name());
        entity.setAddress(request.address());
        entity.setLatitude(request.latitude());
        entity.setLongitude(request.longitude());
    }
}