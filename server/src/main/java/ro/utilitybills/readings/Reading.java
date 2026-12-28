package ro.utilitybills.readings;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ro.utilitybills.meters.Meter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "readings",
        uniqueConstraints = @UniqueConstraint(columnNames = {"meter_id", "read_at"}))
@Getter
@Setter
@NoArgsConstructor
public class Reading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meter_id", nullable = false)
    private Meter meter;

    @Column(name = "read_at", nullable = false)
    private LocalDateTime readAt;

    @Column(name = "index_value", nullable = false, precision = 12, scale = 3)
    private BigDecimal indexValue;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private ReadingSource source;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}