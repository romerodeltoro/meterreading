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

    List<Reading> findByMeterIdOrderByReadingDateDesc(UUID meterId);

    List<Reading> findByMeterIdOrderByReadingDateAsc(UUID meterId);

    Optional<Reading> findByMeterIdAndReadingDate(UUID meterId, LocalDate readingDate);

    @Query("SELECT r FROM Reading r WHERE r.meter.id = :meterId " +
            "AND r.readingDate < :beforeDate " +
            "ORDER BY r.readingDate DESC, r.createdAt DESC LIMIT 1")
    Optional<Reading> findPreviousReading(@Param("meterId") UUID meterId,
                                          @Param("beforeDate") LocalDate beforeDate);

    List<Reading> findByMeterIdAndReadingDateAfterOrderByReadingDateAsc(UUID meterId, LocalDate afterDate);

    Optional<Reading> findTopByMeterIdOrderByReadingDateDesc(UUID meterId);
}