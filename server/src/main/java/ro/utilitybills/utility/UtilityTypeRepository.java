package ro.utilitybills.utility;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data genereaza implementarea automat.
 * JpaRepository ofera deja: findAll, findById, save, deleteById, existsById etc.
 * Metodele de mai jos sunt "derived queries": SQL-ul se deduce din numele metodei.
 */
public interface UtilityTypeRepository extends JpaRepository<UtilityType, Long> {

    Optional<UtilityType> findByCode(String code);   // SELECT ... WHERE code = ?

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id); // folosit la update
}
