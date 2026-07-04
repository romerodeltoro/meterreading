package com.meterreading.app.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "readings",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"meter_id", "reading_date"})
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reading {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "meter_id", nullable = false)
    private Meter meter;

    @Column(name = "value", nullable = false, precision = 12, scale = 2)
    private BigDecimal value;

    @Column(name = "reading_date", nullable = false)
    private LocalDate readingDate;

    @Column(name = "consumption", precision = 12, scale = 2)
    private BigDecimal consumption;

    @Column(name = "tariff", precision = 10, scale = 2)
    private BigDecimal tariff;

    @Column(name = "cost", precision = 12, scale = 2)
    private BigDecimal cost;

    /**
     * Ссылка на тариф, по которому рассчитана стоимость.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tariff_id")
    private TariffHistory tariffHistory;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}