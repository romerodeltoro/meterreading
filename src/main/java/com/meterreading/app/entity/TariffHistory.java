package com.meterreading.app.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tariff_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TariffHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "meter_id", nullable = false)
    private Meter meter;

    @Column(name = "tariff", precision = 10, scale = 2)
    private BigDecimal tariff;

    @Column(name = "water_disposal_tariff", precision = 10, scale = 2)
    private BigDecimal waterDisposalTariff;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /**
     * Флаг тарифа по умолчанию.
     * Используется для автоматического выбора при внесении показаний.
     * Только один тариф для счётчика может быть дефолтным.
     */
    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private Boolean isDefault = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}