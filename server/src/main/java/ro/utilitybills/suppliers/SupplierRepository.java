package ro.utilitybills.suppliers;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    Optional<Supplier> findByName(String name);   // SELECT ... WHERE name = ?

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id); // folosit la update
}
