package com.meterreading.app.repository;

import com.meterreading.app.entity.TariffHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TariffHistoryRepository extends JpaRepository<TariffHistory, UUID> {

    /**
     * Все тарифы счётчика, отсортированные по дате начала действия.
     */
    List<TariffHistory> findByMeterIdOrderByStartDateDesc(UUID meterId);

    /**
     * Тариф по умолчанию для счётчика.
     */
    Optional<TariffHistory> findByMeterIdAndIsDefaultTrue(UUID meterId);

    /**
     * Сбросить флаг is_default для всех тарифов счётчика.
     */
    @Modifying
    @Query("UPDATE TariffHistory t SET t.isDefault = false WHERE t.meter.id = :meterId")
    void resetDefaultTariffs(@Param("meterId") UUID meterId);

    /**
     * Тарифы, активные на указанную дату.
     */
    @Query("""
        SELECT t FROM TariffHistory t
        WHERE t.meter.id = :meterId AND t.startDate <= :date
        ORDER BY t.startDate DESC
    """)
    List<TariffHistory> findActiveTariffs(@Param("meterId") UUID meterId, @Param("date") LocalDate date);

    List<TariffHistory> findByMeterIdOrderByStartDateAsc(UUID meterId);

}