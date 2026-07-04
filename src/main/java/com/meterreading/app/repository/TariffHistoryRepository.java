package com.meterreading.app.repository;

import com.meterreading.app.entity.TariffHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TariffHistoryRepository extends JpaRepository<TariffHistory, UUID> {

    @Query("""
        SELECT t FROM TariffHistory t
        WHERE t.meter.id = :meterId
          AND t.startDate <= :date
        ORDER BY t.startDate DESC
        LIMIT 1
    """)
    Optional<TariffHistory> findActiveTariff(@Param("meterId") UUID meterId,
                                             @Param("date") LocalDate date);

    Optional<TariffHistory> findTopByMeterIdOrderByStartDateDesc(UUID meterId);
}