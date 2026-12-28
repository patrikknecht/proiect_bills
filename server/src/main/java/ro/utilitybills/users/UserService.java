package ro.utilitybills.users;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.ConflictException;
import ro.utilitybills.common.NotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository repository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public List<UserResponse> findAll() {
        return repository.findAll().stream()
                .map(UserResponse::from)
                .toList();
    }

    public UserResponse findById(Long id) {
        return UserResponse.from(getOrThrow(id));
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new ConflictException("Exista deja un utilizator cu emailul " + request.email());
        }
        User entity = new User();
        copy(request, entity);
        return UserResponse.from(repository.save(entity));
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        User entity = getOrThrow(id);
        if (repository.existsByEmailAndIdNot(request.email(), id)) {
            throw new ConflictException("Exista deja un utilizator cu emailul " + request.email());
        }
        copy(request, entity);
        // nu e nevoie de save(): entitatea e "managed", modificarile se scriu la commit
        return UserResponse.from(entity);
    }

    @Transactional
    public void delete(Long id) {
        User entity = getOrThrow(id);
        repository.delete(entity);
        repository.flush();
    }

    private User getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Utilizatorul " + id + " nu exista"));
    }

    private void copy(UserRequest request, User entity) {
        entity.setName(request.name());
        entity.setEmail(request.email());
        entity.setPasswordHash(encoder.encode(request.password()));
    }
}
