// MeterRepository.java
package com.meterreading.app.repository;

import com.meterreading.app.entity.Meter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface MeterRepository extends JpaRepository<Meter, UUID> {
    List<Meter> findAllByOrderByCreatedAtDesc();
}
