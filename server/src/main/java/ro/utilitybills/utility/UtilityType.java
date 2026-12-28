package ro.utilitybills.utility;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entitate JPA = un rand din tabelul utility_types.
 * Cu ddl-auto=validate, Hibernate verifica la pornire ca numele si tipurile
 * coloanelor de aici se potrivesc cu tabelul din MySQL.
 */
@Entity
@Table(name = "utility_types")
@Getter
@Setter
@NoArgsConstructor
public class UtilityType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // AUTO_INCREMENT
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;            // ELECTRICITY, GAS, WATER

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 10)
    private String unit;            // kWh, m3

    @CreationTimestamp              // completat automat la insert
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
