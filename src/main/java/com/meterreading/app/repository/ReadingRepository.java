// ReadingRepository.java
package com.meterreading.app.repository;

import com.meterreading.app.entity.Reading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReadingRepository extends JpaRepository<Reading, UUID> {

    // Все показания счетчика, отсортированные по дате
    List<Reading> findByMeterIdOrderByReadingDateAsc(UUID meterId);

    // Последнее показание счетчика
    Optional<Reading> findTopByMeterIdOrderByReadingDateDesc(UUID meterId);

    // Показания за период
    @Query("SELECT r FROM Reading r WHERE r.meter.id = :meterId " +
            "AND r.readingDate BETWEEN :startDate AND :endDate " +
            "ORDER BY r.readingDate ASC")
    List<Reading> findByMeterIdAndPeriod(
            @Param("meterId") UUID meterId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // Предыдущее показание перед определенной датой
    @Query("SELECT r FROM Reading r WHERE r.meter.id = :meterId " +
            "AND r.readingDate < :beforeDate " +
            "ORDER BY r.readingDate DESC LIMIT 1")
    Optional<Reading> findPreviousReading(
            @Param("meterId") UUID meterId,
            @Param("beforeDate") LocalDate beforeDate
    );
}
