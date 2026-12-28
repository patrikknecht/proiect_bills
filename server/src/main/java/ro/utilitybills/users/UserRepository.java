package ro.utilitybills.users;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);   // SELECT ... WHERE email = ?

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id); // folosit la update
}
